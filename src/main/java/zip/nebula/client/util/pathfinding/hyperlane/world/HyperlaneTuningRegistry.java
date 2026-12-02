package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public final class HyperlaneTuningRegistry {
    public static final class Entry {
        public final int index;
        public final String name;
        public final float defaultValue;
        public final boolean baked;
        public final String doc;
        private volatile float value;

        Entry(int index, String name, float defaultValue, boolean baked, String doc) {
            this.index = index;
            this.name = name;
            this.defaultValue = defaultValue;
            this.baked = baked;
            this.doc = doc;
            this.value = defaultValue;
        }

        public float getValue() {
            return this.value;
        }

        public void setValue(float newValue) {
            this.value = newValue;
        }

        public void reset() {
            this.value = this.defaultValue;
        }
    }

    private final List<Entry> entries;
    private final Map<String, Entry> byName;
    private final AtomicInteger workerThreads = new AtomicInteger(4);
    private final AtomicInteger searchThreads = new AtomicInteger(4);

    public HyperlaneTuningRegistry() {
        List<Entry> list = createDefaultEntries();
        this.entries = Collections.unmodifiableList(list);
        Map<String, Entry> map = new HashMap<>(list.size() * 2);
        for (int i = 0, n = list.size(); i < n; i++) {
            Entry e = list.get(i);
            map.put(e.name, e);
        }
        this.byName = Collections.unmodifiableMap(map);
    }

    public List<Entry> getEntries() {
        return this.entries;
    }

    public float getFloat(String name, float fallback) {
        Entry e = this.byName.get(name);
        return e != null ? e.getValue() : fallback;
    }

    public boolean getBool(String name, boolean fallback) {
        Entry e = this.byName.get(name);
        return e != null ? e.getValue() >= 0.5F : fallback;
    }

    public void configureThreads(int worker, int search) {
        this.workerThreads.set(Math.clamp(worker, 1, 16));
        this.searchThreads.set(Math.clamp(search, 1, 16));
    }

    public int getWorkerThreads() {
        return this.workerThreads.get();
    }

    public int getSearchThreads() {
        return this.searchThreads.get();
    }

    public synchronized void resetAll() {
        for (int i = 0, n = this.entries.size(); i < n; i++) {
            this.entries.get(i).reset();
        }
    }

    public synchronized byte[] handleApplyOrResetOpcode(byte[] payload, Runnable onBakedChanged) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int count = reader.readI32();
        if (count == -1) {
            if (this.resetEntriesAndCheckBaked() && onBakedChanged != null) {
                onBakedChanged.run();
            }
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
        }
        if (count < 0 || count > 4096) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }

        List<String> unknownKeys = new ArrayList<>();
        boolean bakedChanged = this.applyTuningUpdates(reader, count, unknownKeys);
        if (bakedChanged && onBakedChanged != null) {
            onBakedChanged.run();
        }
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(4 + unknownKeys.size() * 24);
        writer.writeI32(unknownKeys.size());
        for (int i = 0, n = unknownKeys.size(); i < n; i++) {
            writer.writeUtf8(unknownKeys.get(i));
        }
        return writer.toByteArray();
    }

    private boolean resetEntriesAndCheckBaked() {
        boolean bakedChanged = false;
        for (int i = 0, n = this.entries.size(); i < n; i++) {
            Entry e = this.entries.get(i);
            if (Float.compare(e.getValue(), e.defaultValue) != 0) {
                if (e.baked) {
                    bakedChanged = true;
                }
                e.reset();
            }
        }
        return bakedChanged;
    }

    private boolean applyTuningUpdates(
        HyperlaneBinaryCodec.Reader reader,
        int count,
        List<String> unknownKeys
    ) {
        boolean bakedChanged = false;
        for (int i = 0; i < count; i++) {
            String key = reader.readUtf8();
            float val = reader.readF32();
            Entry entry = this.byName.get(key);
            if (entry == null) {
                unknownKeys.add(key);
                continue;
            }
            float target = Float.isNaN(val) ? entry.defaultValue : val;
            if (!Float.isFinite(target)) {
                unknownKeys.add(key);
                continue;
            }
            if (Float.compare(entry.getValue(), target) != 0) {
                entry.setValue(target);
                if (entry.baked) {
                    bakedChanged = true;
                }
            }
        }
        return bakedChanged;
    }

    public byte[] serializeListOpcode() {
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(28672);
        writer.writeI32(this.entries.size());
        for (int i = 0, n = this.entries.size(); i < n; i++) {
            Entry e = this.entries.get(i);
            writer.writeUtf8(e.name);
            writer.writeF32(e.getValue());
            writer.writeF32(e.defaultValue);
            writer.writeBool(e.baked);
            writer.writeUtf8(e.doc);
        }
        return writer.toByteArray();
    }

    private static List<Entry> createDefaultEntries() {
        List<Entry> list = new ArrayList<>(86);
        registerWalkDefaults(list);
        registerParkourDefaults(list);
        registerFlyDefaults(list);
        registerAotvPrimaryDefaults(list);
        registerAotvSecondaryDefaults(list);
        registerPlanDefaults(list);
        return list;
    }

    private static void registerWalkDefaults(List<Entry> l) {
        add(l, 0, "walk.wall", 1.5F, true, "Extra cost per block walked with a wall (something the body bumps into above step height) right beside the  feet, in blocks. It fades with the gap to the wall and is gone at `wall_reach`.");
        add(l, 1, "walk.step", 0.4F, true, "The same for a one block step up beside the feet (a terrace edge, a low wall the player could jump onto).");
        add(l, 2, "walk.ledge", 1.0F, true, "The same for a drop of two blocks or more beside the feet (a cliff edge, a bridge's side).");
        add(l, 3, "walk.wall_reach", 3.0F, true, "The gap to a wall, step or ledge, in blocks, at which its price is gone. Spots further off are free. The  derived clearance reaches gaps of 3.5 blocks, so larger values act as 3.5.");
        add(l, 4, "walk.jump", 6.0F, true, "Cost of a jump up one block, in blocks of walking (a higher jump costs `jump * rise^1.5`). On top of it  comes the leap the client measured for the player.");
        add(l, 5, "walk.jump_boost", 2.0F, false, "Extra cost of a jump per block of jump height over a plain jump (Jump Boost: longer in the air), in blocks.");
        add(l, 6, "walk.leap_chain", 1.0F, false, "Whether a walk prices a Jump Boost leap up a stair as one jump (1) or every step up it as a jump of its own (0).  Holding forward, a leap that rises over several steps comes down on a later one: it pays one jump's price and  its leap, and each further step it passes `leap_step`.");
        add(l, 7, "walk.leap_reach", 0.8F, false, "How far a leap is counted to carry, as a share of how far a sprint jump with the keys held flies: a walker  that slowed down before the takeoff flies less far.");
        add(l, 8, "walk.leap_step", 1.0F, false, "Cost of each further step a leap passes over, in blocks, in place of a jump's price and its leap.");
        add(l, 9, "walk.drop", 2.0F, true, "Cost of a drop of up to one and a quarter blocks, in blocks of walking. Steps down of 0.6 or less are free.");
        add(l, 10, "walk.fall", 4.0F, true, "Cost per block of a deeper drop (a two block drop costs 8 at 4), in blocks of walking.");
        add(l, 11, "walk.sneak_speed", 0.23F, true, "How fast a sneaking player walks, as a share of the walking speed the costs are in (sprinting): vanilla  sneaks at 0.3 of walking, which is 1/1.3 of sprinting. Steps into, out of or between sneak-only spots cost  their length over this.");
        add(l, 12, "walk.area", 4.0F, false, "Extra cost per block walked on the rim of a blacklisted area, in blocks. It fades with the gap to the area  and is gone at `area_reach`, so walks keep off a rim the walker can't follow without straying in.");
        add(l, 13, "walk.area_reach", 1.5F, false, "The gap to a blacklisted area, in blocks, at which its price is gone. Shortcuts keep this far off an area  too, unless their ends are closer.");
        add(l, 14, "walk.lava", 1.0F, true, "Price per tick spent in lava, in blocks of walking. A body swims lava at about 0.04 blocks a tick whichever  way it goes (25 ticks a block), and it burns all the while, so a walk takes it only when no way round is  worth that much more.");
        add(l, 15, "walk.hazard", 20.0F, true, "Price of each step onto a spot where the body touches a hazard other than lava (a magma block, fire, a  cactus, a sweet berry bush, powder snow, a lit campfire), in blocks of walking.");
    }

    private static void registerParkourDefaults(List<Entry> l) {
        add(l, 16, "parkour.enabled", 1.0F, false, "Whether walks jump gaps at all (1 on, 0 off).");
        add(l, 17, "parkour.base", 1.5F, false, "Every jump, in blocks of walking, on top of its time.");
        add(l, 18, "parkour.margin", 8.0F, false, "A jump whose landing keeps less than `margin_room` blocks of footing on some side (it flies a little more or  less, or drifts sideways) pays up to this much more, in blocks, growing as the square of the room it lacks.");
        add(l, 19, "parkour.margin_room", 0.3F, false, "The footing, in blocks, a landing keeps all round for the jump to pay no margin price.");
        add(l, 20, "parkour.tight", 6.0F, false, "A jump that only lands taking off on its last tick on the ground (a tick sooner falls short) pays this much  more, in blocks: the takeoff has to be timed to the tick.");
        add(l, 21, "parkour.narrow", 12.0F, false, "A jump that only lands taking off on its exact line (a tenth of a block beside it or two degrees off its  heading comes down elsewhere) pays this much more, in blocks: a run has to line up on it to the hundredth.");
        add(l, 22, "parkour.neo", 30.0F, false, "A neo (a jump round a wall on the straight way, its keys turned back toward the landing in the air) pays this  much more, in blocks: it is taken where the way round is far longer, not to save a few steps of an easy route.");
        add(l, 23, "parkour.momentum", 30.0F, false, "A jump with momentum (a run-up of sprint jumps from rest, started on its exact spot) pays this much more, in  blocks: the walk stops and sets up for it.");
        add(l, 24, "parkour.settle", 4.0F, false, "A jump off a ladder or a vine from rest, when the way there caught it in the air still moving across, pays this  much more, in blocks: the body has to brake and settle on it first (a jump off from the catch itself doesn't).");
        add(l, 25, "parkour.fall", 1.0F, false, "What missing a jump costs, per block the player falls into the gap (counted up to 24), in blocks.");
        add(l, 26, "parkour.void", 60.0F, false, "What missing a jump over the void costs, in blocks.");
        add(l, 27, "parkour.lava", 60.0F, false, "What missing a jump over lava costs, in blocks.");
        add(l, 28, "parkour.miss_share", 0.15F, false, "How much a miss costs as a share of the miss prices above, at a landing with full room and a takeoff not  timed to the tick. Missing gets likelier as the room shrinks: the share grows to 1 with no room left.");
        add(l, 29, "parkour.order", 2.0F, false, "How a search at a heuristic weight over 1 orders the jumps it hasn't worked out: at its cost so far, this many  times the least the jump costs, and the estimate from its landing (1: the least the jump costs once, the  order of an exact search). Most of a jump's price is its risk, known only once it is flown, so its least cost  is far under what it comes out at: counted twice, cold walks of 60 blocks or more on islands flew 37 to 56%  fewer jumps for paths within 2% of the cost on average (11% at worst), and walks of 16 to 48 blocks worked  out 2.8 to 6.1 times fewer, a quarter of them dearer (by 7% on average, 35% at worst). Only the order changes:  what a jump is left out for is still decided by its least cost, and a search at weight 1 stays exact.");
    }

    private static void registerFlyDefaults(List<Entry> l) {
        add(l, 30, "fly.near1", 6.0F, false, "Extra cost per block flown with an obstacle touching the body's neighborhood (clearance 1), in blocks of  open flight.");
        add(l, 31, "fly.near2", 2.0F, false, "Extra cost per block with the nearest obstacle 2 blocks off (clearance 2).");
        add(l, 32, "fly.near3", 0.5F, false, "Extra cost per block with the nearest obstacle 3 blocks off (clearance 3).");
        add(l, 33, "fly.reach", 8.0F, false, "How far obstacles are felt, in blocks (whole, at most 15): past the steep first three, a gentle price  fades out to nothing here, so flights drift aside early instead of turning hard a few blocks off.");
        add(l, 34, "fly.far", 0.3F, false, "The gentle price per block at clearance 4, in blocks of open flight, on top of the steep ones closer in.  It falls linearly to nothing past `reach`.");
        add(l, 35, "fly.ground_reach", 8.0F, false, "How far below the body obstacles are felt, in blocks (3 to `reach`): the height over the ground flights  like to keep.");
        add(l, 36, "fly.floor", 8.0F, false, "Extra cost per block flown with the feet on a floor (a 2-high tunnel, a sill), in blocks of open flight.  The rise from the start and the drop onto the goal don't pay it.");
        add(l, 37, "fly.takeoff_rise", 2.0F, false, "How many blocks a flight from the ground rises straight up before it heads off, and how many it drops  straight down onto a goal on the ground.");
        add(l, 38, "fly.round", 1.0F, false, "How round flights are: how far a curve through a corner leans out along its neighbors (0 keeps  corners, 1 is a Catmull-Rom curve).");
        add(l, 39, "fly.spacing", 1.0F, false, "Blocks between a flight's points along its curve.");
        add(l, 40, "fly.weight", 1.3F, false, "How far flight searches lean on their estimate (1 finds the cheapest flights, more searches fewer cells).");
        add(l, 41, "fly.plan_comfort", 0.25F, false, "How much of a flight's clearance and floor prices plans count as ticks, as walks count a share of theirs:  enough to keep plans' flights where flights alone go, little enough that flying is weighed against walking  and teleports by about how long it takes.");
    }

    private static void registerAotvPrimaryDefaults(List<Entry> l) {
        add(l, 42, "aotv.turn_90", 4.0F, false, "What turning 90 degrees between two teleports costs, in teleports. The angle is the one between the two views.");
        add(l, 43, "aotv.turn_power", 1.5F, false, "How a turn's price grows with its angle: (angle / 90) to this power. Over 1, a curve of small turns costs  less than one sharp turn of the same total, so chains bend early and smoothly round what stands in the way.");
        add(l, 44, "aotv.zigzag", 1.5F, false, "What a turn against the one before it costs on top, in teleports: left after right, down after up (a zig-zag).");
        add(l, 45, "aotv.zigzag_min", 4.0F, false, "Turns smaller than this many degrees (sideways and up or down apart) never count as zig-zags: the views'  grid wobbles.");
        add(l, 46, "aotv.reversal", 16.0F, false, "What turning back costs on top, in teleports, from full price over `reversal_angle` + 15 degrees, fading in  from `reversal_angle` - 15: only taken when nothing else gets there.");
        add(l, 47, "aotv.reversal_angle", 120.0F, false, "The angle, in degrees, a turn back starts at.");
        add(l, 48, "aotv.tight", 0.5F, false, "What a teleport through the air costs on top, in teleports, when its way only has the least room (a block around  the body) rather than two: a player off the plan's spot teleports a little beside it. The least room keeps no  air under the feet, so such a way may skim a floor or a ledge's corner that a player a little lower (falling  while the view turns) runs into.");
        add(l, 49, "aotv.room", 1.0F, false, "What a teleport costs on top, in teleports, when its whole way has the least room a teleport through clear air keeps (a  block around the body, nothing more under the feet), fading with the room to nothing at `room_reach`: each  block of the way pays its share by the room there. Chains are bells through open air, high over ridges,  treetops and the floors of high halls. The first blocks of a takeoff and the last of a teleport down onto the  ground don't pay it.");
        add(l, 50, "aotv.room_reach", 6.0F, false, "The room under the feet, in blocks (a block more beside the body and two more over the head), at which  `room` is gone (whole, at most 8).");
        add(l, 51, "aotv.fragile", 1.0F, false, "What a teleport that passes close to blocks (a takeoff, a teleport down onto the ground) costs on top, in teleports,  when it only keeps its outcome 0.3 blocks off the spot it is teleport from, not `safe_margin`.");
        add(l, 52, "aotv.safe_margin", 0.6F, false, "How far off its spot, in blocks, a teleport close to blocks must keep its outcome to count as safe.");
        add(l, 53, "aotv.unsteady", 3.0F, false, "What a teleport costs on top, in teleports, when it only goes where it was planned from its very spot (it changes  outcome 0.3 blocks off: it grazes a block or slips through a gap with no room). The executor replans when a  teleport lands off its prediction, so such a teleport is a risk to price, taken only where nothing safer goes.");
        add(l, 54, "aotv.sliver", 20.0F, false, "What an unsteady teleport costs on top of `unsteady`, in teleports, when it doesn't keep its outcome even  `sliver_margin` off its spot: it only goes through a gap the model's whole-block checks happen to leave along  one thin line (in game, 2026-10-21, a takeoff up past a roof's edge flew its whole way from 0.02 blocks off  the server's spot and nowhere else, and the server stopped it under the roof every time). Taken only when  nothing else gets there.");
        add(l, 55, "aotv.sliver_margin", 0.1F, false, "How far off its spot, in blocks, an unsteady teleport must keep its outcome not to pay `sliver`.");
    }

    private static void registerAotvSecondaryDefaults(List<Entry> l) {
        add(l, 56, "aotv.air_drop", 1.0F, false, "How far under its spot, in blocks, a teleport from the air close to blocks must keep its outcome to count as  safe: the player falls while the view turns to it (a block is about four ticks of falling from rest).");
        add(l, 57, "aotv.dropped", 3.0F, false, "What a teleport from the air close to blocks costs on top, in teleports, when it doesn't keep its outcome  `air_drop` under its spot. One up onto a ledge from under its lip hits the ledge's side once the player fell a  little, and every teleport after that goes from under the ledge: a chain climbs a teleport or two higher first  and comes down onto the ledge instead.");
        add(l, 58, "aotv.near_blocks", 2.0F, false, "What a teleport costs on top, in teleports, when it ends in the air close to blocks (stopped by one, or landing  where the air has less than a block of room): the chain goes on from there in the air, or the player falls.");
        add(l, 59, "aotv.fall_land", 0.5F, false, "What coming down after a teleport that ends in the air costs on top, in teleports, besides the fall's time: the  player stops teleporting and falls to the floor below.");
        add(l, 60, "aotv.exact_margin", 0.15F, false, "How far off its spot, in blocks, a trip's last teleport must still land on the goal's block for the trip to end  with it. Less than the 0.3 other teleports keep: the executor aims the last teleport at its landing from wherever  the player is, so only the model's and the aim's errors are left. At 0.3 a teleport down onto flat ground at a  usual slant can't keep its block (the slant stretches the margin along the ground), and on the bench a  tenth more plans ended in a walk.");
        add(l, 61, "aotv.search_shape", 1.0F, false, "How much of a chain's shape price orders the chain search before it has a chain (1 for all of it, 0 for  teleports alone, which finds a first chain soonest). A search that finds none for a while goes on by teleports  alone, and the refinement after the first chain always orders by the whole price.");
        add(l, 62, "aotv.first_turn", 1.0F, false, "How much of a turn's price a chain's first teleport pays, for heading off the line to the goal (sideways only,  and the less the steeper the teleport, so a takeoff up a shaft pays nothing): 1 prices it as a turn from a view  along that line. A first teleport drifting off early round what stands in the way still pays for itself.");
        add(l, 63, "aotv.pitch", 1.0F, false, "What the up or down part of a turn costs on top of the turn, as a share of a turn of that angle: the change  of the sine of the pitch between the two views, read as the sine of half a turn (exact near level, gentler  for steep views). Climbs and descents start early and rise gently instead of one sudden steep teleport.");
        add(l, 64, "aotv.first_pitch", 0.5F, false, "How much of a turn's price (the turn and its up or down part) a chain's first teleport pays for its pitch away  from a level view, as a player walking up to it holds: at 0.5 a takeoff 70 degrees up pays half of what  turning 70 degrees mid-chain does. At 1 a plan through a high hall skimmed its floor: the chain's own search  seeds a floor chain, and the planner stopped on it before trying the climb into the hall's open air.");
        add(l, 65, "aotv.plan_order", 0.8F, false, "What plans expect a teleport's shape to cost on top of it, in teleports, when they order states (not when they  bound them). About what chains pay on average (turns and room): lower makes plans search longer for the same  chains, higher makes them greedier. At 0.3 with the turn and room prices, `wa` plans took 40% longer. Raised  from 0.6 with the dearer turns and pitch, which made plans search longer at 0.6.");
        add(l, 66, "aotv.plan_shape", 0.6F, false, "How much of a chain's shape price (turns, pitch, room, risks) plans count as ticks, as walks and flights count a  share of their comfort prices: shape picks which chain a plan takes, and this keeps it from deciding whether the  plan teleports at all. At 1 the dearer turns and pitch prices halved the teleports in the Dwarven Mines at  in-game speeds (walking 1.12 blocks a tick, teleports 4.9 ticks). 0.6 brings them back to what they were  before those prices, with faster travel on every island.");
        add(l, 67, "ew.turn", 2.0F, false, "What turning between two warps of a plan costs on top of the turn's own time, in ticks per 180 degrees.  A warp costs about 12 ticks, so this only decides between ways within a few ticks of each other.");
        add(l, 68, "ew.straight", 0.0F, false, "How the teleport searches weigh turning in the order they look at landings: a landing straight back from the  last teleport's direction counts as this many blocks further from the goal than one straight ahead (half as many  at 90 degrees). Off by default: at 80, a few trips in a hundred turn back less but a few take a teleport more  (which skips the chain's landings allow moves with the order). Chains are straightened after the search  either way, without changing their teleports.");
    }

    private static void registerPlanDefaults(List<Entry> l) {
        add(l, 69, "plan.end_walk", 24.0F, false, "How far a walk after the plan's last teleport or flight goes at its plain price when only `l` lets the plan  walk, in blocks walked.");
        add(l, 70, "plan.end_walk_price", 10.0F, false, "What each block of such a walk past `end_walk` costs on top, in ticks (a block takes about 3.6 at a sprint):  steep, so a longer walk ends a plan only where teleports and flight can't end it sooner.");
        add(l, 71, "plan.air_start", 4.0F, false, "What starting to fly in the air after a teleport takes (the double tap while falling), in ticks.");
        add(l, 72, "plan.sink", 2.0F, false, "What a teleport from flight that lands on a block costs on top, in ticks: the player hovers there (flight  stays on) and sinks onto the block before going on.");
        add(l, 73, "plan.cramped", 24.0F, false, "What an Instant Transmission teleport whose way passes somewhere enclosed costs on top, in ticks: less than a  block over the head or on both sides of the body (an arch, a doorway, under a ledge), its takeoff and landing  left out. Teleports are for open air, walks go through cramped places.");
        add(l, 74, "plan.cramped_room", 1.5F, false, "The room, in blocks, over the head or on both sides of the body within which a teleport's way counts as enclosed  for `cramped`.");
        add(l, 75, "plan.switch", 3.0F, false, "What each change of mode costs on top, in ticks (walking, flying, etherwarps and teleports are each one): a plan  mixes modes where that saves more than this.");
        add(l, 76, "plan.covered_takeoff", 20.0F, false, "What taking off under cover costs on top, in ticks: something over the head within `cover_height` blocks (a  tree, a roof). Plans that may walk walk out into the open first where that is quicker than this.");
        add(l, 77, "plan.cover_height", 6.0F, false, "How far over the head, in blocks, something has to be for a takeoff under it to count as covered.");
        add(l, 78, "plan.short_warp", 16.0F, false, "What the last etherwarp onto the goal (`t`) costs on top when it goes from close by, in blocks of walking (ticks  at the player's walking speed): from under `short_warp_dist` blocks away, unless the player is in the air at  least `short_warp_drop` blocks over the goal. Only where the plan may walk onto the goal and etherwarps are  not a mode of their own. Steep, so a close goal is walked to unless the walk is long (round a cliff, up a  climb) or there is none.");
        add(l, 79, "plan.short_warp_dist", 12.0F, false, "How far from the goal, feet to feet in blocks, a last etherwarp onto it counts as going from close by.");
        add(l, 80, "plan.short_warp_drop", 3.0F, false, "How high over the goal's feet, in blocks, a player in the air (falling after a teleport, or flying) has to be  for a last etherwarp from close by to go at its plain price.");
        add(l, 81, "plan.short_hop", 20.0F, false, "What an Instant Transmission teleport from the ground that moves the player less than `short_hop_dist` blocks  costs on top, in ticks, where the plan may walk: a wall stops it short (a hop onto a ledge or up a step), it  hinges on a block's edge, and a player walks or jumps there instead.");
        add(l, 82, "plan.short_hop_dist", 4.0F, false, "How far, in blocks, a teleport from the ground has to move the player not to count as a short hop.");
        add(l, 83, "plan.floor_teleport", 8.0F, false, "What an Instant Transmission teleport from the ground that comes down on the ground at about the height it left  (within 1.5 blocks) costs on top, in ticks, where the plan may walk: a teleport along a floor, which catches  ledges and lands a block or two off, and saves little over walking there. Teleports that take off into the air,  climb or drop don't pay it.");
        add(l, 84, "plan.runup", 3.0F, false, "How far back along the walk to an Instant Transmission teleport from the ground, in blocks, the teleport is  checked to go from too. A walk lined up with the teleport (`runup_angle`) whose last blocks all keep its outcome  is a run-up: the executor teleports mid-stride from wherever the player is in it, rather than stopping on the  spot and turning there, so the teleport doesn't pay the aim before a chain. 0 turns run-ups off.");
        add(l, 85, "plan.runup_angle", 30.0F, false, "The most, in degrees, a teleport's view may head sideways off the way the walk runs up to it for the walk to  count as its run-up. Steep teleports (up or down a shaft) are always lined up.");
    }

    private static void add(List<Entry> list, int idx, String name, float def, boolean baked, String doc) {
        list.add(new Entry(idx, name, def, baked, doc));
    }
}
