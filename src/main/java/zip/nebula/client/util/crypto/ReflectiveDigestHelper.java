package zip.nebula.client.util.crypto;

import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class ReflectiveDigestHelper {
   public static int k;
   public static String a;
   public static String j;
   public static MessageDigest b;
   public static ConcurrentHashMap c;
   public static ConcurrentHashMap d;
   public static final boolean e = false;
   public static String f;
   public static ConcurrentHashMap g;
   public static ConcurrentHashMap h;
   public static final String x = "";
   public static PrintWriter writer;

   static {
      k = 5;
      a = "SHA-512";
      j = "UTF-8";
      f = "\b";

      try {
         Class.forName("java.security.MessageDigest");
         Class.forName("java.math.BigInteger");
         "".getBytes(j);
         b = MessageDigest.getInstance(a);
         c = new ConcurrentHashMap(k);
         d = new ConcurrentHashMap();
         d.put(byte.class, "B");
         d.put(boolean.class, "Z");
         d.put(short.class, "S");
         d.put(char.class, "C");
         d.put(int.class, "I");
         d.put(long.class, "J");
         d.put(float.class, "F");
         d.put(double.class, "D");
         g = new ConcurrentHashMap(k);
         h = new ConcurrentHashMap();
         a(c);
         b(c);
         c(c);
         d(c);
         e(c);
         f(c);
         g(c);
         h(c);
         i(c);
         j(c);
         k(c);
      } catch (Exception ex) {
      }
   }

   private static void e(ConcurrentHashMap concurrentHashMap) {
   }

   private static void i(ConcurrentHashMap concurrentHashMap) {
   }

   private static String b(String str) {
      String text = (String)g.get(str);
      if (text == null && text != "") {
         b.reset();

         try {
            b.update(str.getBytes(j));
         } catch (UnsupportedEncodingException ex) {
         }

         byte[] byteVals = b.digest();
         BigInteger bigInteger = new BigInteger(byteVals);
         text = (String)c.get(bigInteger);
         if (text != null) {
            text = a(str, text);
            g.put(str, text);
         } else {
            g.put(str, "");
         }
      }

      return text == "" ? null : text;
   }

   public static String b(String str, Class classVal, Class[] classVals) {
      if (b != null && classVal != null) {
         try {
            String name = classVal.getName();
            String text = name.replace('.', '/');
            StringBuilder sb = new StringBuilder();
            sb.append(f);
            sb.append(str);
            sb.append(f);
            if (classVals != null && classVals.length > 0) {
               for (int i = 0; i < classVals.length; i++) {
                  Class classVal2 = classVals[i];
                  sb.append(a(classVal2));
                  sb.append(f);
               }
            }

            String text2 = sb.toString();
            String text3 = text + text2;
            String text4 = b(text3);
            if (text4 != null) {
               return text4;
            } else {
               text4 = a(classVal, text2);
               return text4 != null ? text4 : str;
            }
         } catch (Throwable throwable) {
            return str;
         }
      } else {
         return str;
      }
   }

   private static void b(Class classVal, ArrayList list, ConcurrentHashMap concurrentHashMap) {
      Class superclass = classVal.getSuperclass();
      if (superclass != null && !concurrentHashMap.containsKey(superclass)) {
         list.add(c(superclass));
         concurrentHashMap.put(superclass, superclass);
         b(superclass, list, concurrentHashMap);
      }

      Class[] interfaces = classVal.getInterfaces();

      for (int i = 0; i < interfaces.length; i++) {
         Class classVal2 = interfaces[i];
         if (!concurrentHashMap.containsKey(classVal2)) {
            list.add(c(classVal2));
            concurrentHashMap.put(classVal2, classVal2);
            b(classVal2, list, concurrentHashMap);
         }
      }
   }

   private static ArrayList b(Class classVal) {
      String name = classVal.getName();
      ArrayList list = (ArrayList)h.get(name);
      if (list != null) {
         return list;
      } else {
         ArrayList list2 = new ArrayList();
         ConcurrentHashMap map = new ConcurrentHashMap();
         b(classVal, list2, map);
         h.put(name, list2);
         return list2;
      }
   }

   private static void b(ConcurrentHashMap concurrentHashMap) {
   }

   public static String c(Class classVal, String str) {
      if (b != null && classVal != null) {
         try {
            String name = classVal.getName();
            String text = name.replace('.', '/');
            StringBuilder sb = new StringBuilder();
            sb.append(f);
            sb.append(str);
            String text2 = sb.toString();
            String text3 = text + text2;
            String text4 = b(text3);
            if (text4 != null) {
               return text4;
            } else {
               text4 = a(classVal, text2);
               return text4 != null ? text4 : str;
            }
         } catch (Throwable throwable) {
            return str;
         }
      } else {
         return str;
      }
   }

   private static String c(Class classVal) {
      return classVal.getName().replace('.', '/');
   }

   private static void c(ConcurrentHashMap concurrentHashMap) {
   }

   private static void h(ConcurrentHashMap concurrentHashMap) {
   }

   private static void f(ConcurrentHashMap concurrentHashMap) {
   }

   private static void d(ConcurrentHashMap concurrentHashMap) {
   }

   private static void a(ConcurrentHashMap concurrentHashMap) {
      a(
         concurrentHashMap,
         "\u0002\"Ucjcv56m3tt8xq3y02hoo3qoqdkfajgsquplxzp8cq80ecasmmtrcjsr867gw232cl0twdizc7s65xqxo6r6djy2mzozf4vrke6wp\u0001\uffffd-a9q2xc7kwbp1asw3n9h7bni8urrip6kfwpjrntg0hgwmyxsfm9lgcmk9huademb5c5kko8qgs67hme9jmycjjrs9vum56ak2rfd"
      );
      a(
         concurrentHashMap,
         "\u0002\ufff4%c2h7xbw7mr07dp5gpv9kghsuhabbkomij9z094uxg1o9mfjh2hopt9qr3seslgibtvs26hdk59l285vj4sm8v4j778kf2gw8ud3a\u0002\ufff7\uffb2d-f23p4nk47ru7uqwunnn35vatlj6jne0bv3kz1h4f7mqtovady4w5jdirkykflo88onkzpezp9vmjto4uuxirovkiibwuf99hrs7\u0002)Ld-k84ft8xhj0em6xykqttgyl0peuuxkwagacnled6zzw60vb1qar1belbmp07n0s4be8fakm76ce07ow75ey07n61lkcpssiz6mkz\u0002f\u0013d-jt0qetormlmriv7pld5szw35r0roev2tzlk2hsiiqh021l02h8h122rqipz7mwuuy37bmmaowx97zp8dxvcjly2m3kbbcvp3tpg\u0002$\uff91c-s52vtzr7ql74hn3gk8869hvc2v888r56657gfjhhdp6boem0km68akxnrs1ufdcu6g9x9sar1k15h4xvf4f7g61vifhzn7xajx\u0002,\uff9ec54jd9xr7hgwf9meo0o2dvx6o09auknpfy7w6j7rdz5gq23aiubh91a4qwunwyv7s6pzzgm7vqqxm9hkibauz37yutdd8pp3wwte\u0002\uffb5\ufffbd-atslrp118tylhzoisjmqq0n1168xfheehhetvuwkujyyfp6nbcru4i2pgpxyb9tt333hoois2fr7y2gllk7shsziejj7bhl75ke\u0001xd-c34l65jtw8sj7nq30pb5fhpfl6vaapsaoyh4acr5duabztud60eu4ty6k2oew6te4nfoha86twyfvw13utd3vuvpbuy2i542lw3\u0002\uffb5vc6dwqhwsncdwk7eoe23y30igiw4bhvrd0app09dfy1447u5x981qqtsvix40wz0pkdeafyns8ld4oxjbp5ycikhhrlss1bo5o8b5\u0002\uffdc\uffc6c4funoh7n64cap85cvu6oa2ieckh17p9c628qt55uu7iolmxboa3xph302k4y1joxzalataa9iljod4lullrom46akn9vkgcacce\u0001sd-2cv7mkx8umk0w9gudwzovljcs2vf1ot6i9yuremxxao1k4bo2640h2tuthcfneh0eidxa5ljdd0utpc2o8mtouk7bhf0ujbib09\u0002\ufff8~ck8s9bfa7hvoiibua896n8jp0g9xsp55crekuotrya4xcxm13e5kqwyuhklgwn02x58abk9skry96t975ew0gbtblgi3pl4c6f9i\u0001(d-5c3dwjir7yfldfll8tjygwf15o9sh4rds532hv8lalogsjronghlxzj2bs0bjmkxto1fm9gutsd4u7llgaba6r0rwuamv3kcdpr\u0001<d-21aab857sq7rzlrsnwbtdgl4aibuy4q2awpsfzz9hvz78xk8ws9m96wfr8n1hjw2it2ek684a1d1txaxwosjkzaip33p3ap02nb\u0002\uffa4Ud-c3abs1na3nt3weup8zp29cs5jh6qg2xr20guiy5x2fxxgvfbw7ob5jfbls14wkijfsi5msnn9p1oc7v0rwwunl8zbd162dzlq75\u0002\uff8evcb9j5tle4zlsyadqxq4tgeh4mhw0uw8d8ngxjs0jnkox8qh4cisoln7bxc273vmj8ttkdoi7n51tw1nb8t2vqsswg2f5rlnv4itt\u0001\uffc7cjzngzyzwi9pbzsd5heaoredy0w8p6sxy6updoda5vg45nb1t8aptum9ll7eyjwjv45f4l8y9gvmtxe80svdfr08pz833xys2wl6\u0001\uffebcg49y2yhlp88x4757eufasahc25zf07qhqm9vz4645a55hircyoj9ljydir7qnuhitpmbj9z31ho8ycxvmesvuj0x04vnd4zzi24\u0002\uffff\uff8ad-ckjzm7gownq9n2h8quwo374ztlaqoh0la20ikmw16ipz2i29m3xhn6d7m1ruoupvpqbc6i7wvaosfqhkukgp8ziwyrflvvwh3ql\u0001\uffa8c25p9rqacp09t25jsuo9z8j2btkzu6698ygb0xtc2cuinusc3gonk652ti75e3iu73dzlwi1hes1o1pip13goa15vsjexueyengz\u0002\u0018\uffb8c28qbki0r0p2f639ic2bx0qww5z26hb5xwborf4o0ikg6althbaal58mcocaaao22bswalkfn62grlahutvy0rp3ggg1bfir3r95\u0001vd-15iz4v67hcsb352tp735bt1wjlbf64051hn96niwjs6y8h631o15h5uiud1xgel3m4ezdekb26a9zv1w3qniig1qd6qxew2uxtc\u0001]d-izos04oa8x7ntodp9eh19ycy6wasrsectmm0h0l33ei7t0mow9ueg88qbh7h1efj3cf72sbcgshy2h5pb4sea5zof787vwq4iws\u0002\u0019{c7aat273t4bxoa4oipck4v57x4raxjdarjbot73fb9w3920joegwb2kfr0nvbw1cj8jp550xgdl5315zfkhgh7td4unomssi3rym\u0002\uffc0\ufffec3pncz1yuuwghv6v7fqnt1kqqgv27lf9omna2eeaukk5alrsjfaleiiziep42jjz54v9r2amx6o98xczk6w3zo7lvo71rgmmodsu\u0002\uffb6\uffa5cjqhqz4pu0hv8fka3u0tk0u8ox27zquqz2259fc5390wik7l4ah9mffz1lbtc7twt37wgaaeqz3ixiq5fs1kpxctfbj9uev9e22s\u0001<chsues4ilv7jfc997mhgo4sgp90yglolp5xu7badfrju5okg0fmsejlocks4yal3yw2w0pz9v2mlhqbgpysgdip8m2ybx0xevxus\u0002>Id-d0ijo6uxkdkmd8ak51k0jvdh87a4bsesr88dnsweoiaz9o28m7cekn319sjrshdbil0429oalv3g1lleogujry7ger4l2r45omv\u0001\uffc4c775w43522iaazwwzzwd2s6jp741u1juoni29cyb9tdk0y0zbbwgfyuffqqfultj434lv8kjta33kumzthdkpxc6gt867zje70cs\u0002\uffb1\uffa5d-igy5c6zfvglfjzlwtlaqop25e59t86psbh51m73i08w6d9vx0kczctngeoci3jnlxtal88a2ibryjgrwgnekrrr02q5rh0w41up\u0002\uffe3\uffbbccsovbbe7730yc72nchdtdk1a3jnbptdquuantahyb2h8bj1bsft25cs0evnqjp8k7s0qmapiwwgbd31bqstsfdh3qd2zk9ngmjy\u0002\u00136c8ls8f761cwoakfphzbu8q768n74s2pvqb5833o1ss18i5hsvhngvjpnnkb2o4vetz7sci5d3bg7x6ansykzb28zwivujy7ddmno\u0001\u0012c6668ky5xuafvf2cw3wj04dw7zjinmsdzrb2dokfunx0k7jx2oew8lsylue5qm3856swm3g1fr1kmh2dzwupprbqi030hzhw9k10\u0001\uff83c6u8lzbt4e9p4vyp8qao9cjoyvtm06b3sybivyi95amgxm7jmht15o54yh5p15ybm8cqrh3s5s38kw87i0yb818rfi14spjhhaw2\u0002?qd-aonhvzg6cw5yxsphjg3zzq49diwnwcaxt5grh68x7q3t32y8cbz3osrag0edkv0tg9s2j4s3r8q08mjdfcau9qrxgjx0w6a7iwj\u0002\uffad\uffc0c472rhp309ym7c0svzl4mag5te1xsips0ezaffebf32ljyayr212xbqpmojvnsren2ymz2gjjn53tfcpw0owq7o8on8firakqg14\u0001$cfwvfdb0au51m8la9t83go4dgreov6hv6h97sspnbtyp9i278cqyz4i3v6erc0bicr5wc3ysvriws13hhq57sij4o36ahv3vt8w4\u0001\u0001cis8pus1q65z41p117g6kl9x603hyglo2gna8hzrbx99jj81u3k18v1zt62ne7v9x4q2jeerd3rankqqlq2wm4noex6p02owq1ox\u0001\uffb2cj05m479wz2capgp183vv1z9w2k2of7aobvu6bn5ka5trgznsc59u61gfns4rg45b44qykq8rgfkbtjl8mj8gd9jad9cc72mvutw\u0002\uff8d\uffd1b5djnh7rzy3186u531ekifiyh0jdy1k0ytrnhtr81x1gmculawqpvxeecgo6lwvmw6cydp1u6vjwhzt1s09lezl4j6f70pcw7lh\u0002\u0000\uff9dc989ohckjor9d9wnfwfpa1sczts7i9d8g9n3ouro9szjsj9gauglm6wc33vjqnp4sd3ifykekhtkno2b545qdx28voc8c4kvkibl\u0002\uffdb\u001dcb98mq8qt7hs79yywfy51eki68ckp9km7ozkq9i3hs9p0amhk40xo77s32izlcc5sdqohnf3nv1y3b12jgtaf4er0gomfzeqorpd\u0002\uffe0kd-3eew7l9qftkrpygoizlsi3jqh9adbyzdqlmv06ux0o42ibc7fy2h2u50yeyfdtjxuurmteipak431tpm7wyqmzycxt254a3fqbu\u0002VSd-btn5oi0x9bkd96v3gi6oecv4utw706jh38wst6gsylfarbbs5bsbtikbkaxbauca5gyphgup1us42yrhhis05d237idg75pgyg4\u0001\uff89d-bq7q9jpdon0sr3w4wbti05r9yczulptgwzgo3bmsq9x3tgnqtjygaqzm64hvdar07rqrrjwwd7qxtj52n2cghxlkvxmffkzydij\u0002\uffa9\u000ed-btj2i5ohv418cc2pyiin3h3qtlkdjqb2ccfrkewih6ggcyildx7e30q24zevg09khrmyeiiy2qjnmpb472q7wbf235r0or8elug\u0002\uffdc\uffe3d-f09k1foixfqdd1vhzhgu1aj2f92t2gmwhra342ocz2i8axyk58x0nwlbdytwhfsp9duwl090xidg4qh6zb51wk38p6z4z3rya0g\u0002\uff9d`cdornrplxfenv0torxtovj7xgzkj3y36x9nnfks90vh6ujjynvxo471rmdds2mbt1nqio5hvnvn3frbwfdcht8czg1j75ednfefy\u0002<\uff85d-hrvbu33nhfq3l4ptuael5op7nj96mm8bo8gbql5mf49nxgxqpq856tamfygtjfzu6jus1okiggfviidgmf4kj9pkbgn6zzytfl8\u0001\u0011cc2r4avz3j6w159zih06dk1ktp9qk4crzopz6nwbcypqd3ku2b5ahed2c3grpj7jztx8olxurgr5ozmjeimhttgxdnuezdldnmiv\u0002\\=d-iek7a5683he3t6u43hvqk1x7mlfrsqsrdxkatdyqzbgmpftle1fz9yllxqz9jc9iensjf5xvwlf9c71yihfuhswb4ys604q90zk@\uffa7\b\u0001\uffc0$\u001bp\uff9e\ufffbB\uffde\uffca,\uffd9>\uff84P\ufff7\uffbe\uffc0\uffa8\uffa2\uffce\uffb7\u0016R\uffb8\uffcb\r\uff95+8_\ufff3\uffae\uffc8\uffc3\uff81M\ufff6;Q(\uffb1\ufff4?nb\uffd6\uffe6\uff9a\uffd0\uffc1\uffc3\uffb6U}\uffef\uffedM1\u0006\u000e\uffe1cip32ia7mfhaqu1llojdok4rrmgkpxft40umkxjjxlkc53fqr0cpgyybzq089owqroehbh9e63f2h8y52ea5ohi3ilv23ee59uvz\u0002#kd-hriwiui3vulx1e60q66hm7hhc9sgire3yowc6rja9tob5p5efo6irlesl42lqhxtmt9bie12if4pkzewe9ptz63hjtkctcmf01h\u0001\uffa7cg29ufqteq3zqlpp9sin3wznpc0gcp7rf61daoettnbzyjafhge3kmtvkzl19ycpx3vkhcuvw2w6m759wl8btgu50j7prdtrjcmw\u0002\uffafqcjyjdqtv1b5sij0a19aobi6ia480cgbp82h94tkow7abfjc4i5613oliozwto62urtgxphrpfpz9m56pasqbug6jrxwyxa9hqvcm\u0002\uffc5Cd-84yzgd0ngpnopm5s1k3x5wkss7h1z57uei99ppxl3p3x7grmr3eenambol8mil036kv69ud370pf3g4zr3sz4ptooc6dgf854qs\u0001`cfwcjyuzockl9jygmlil13v6i5mwat7o7okyv6j5t7v8k5oasre8ay174nryxo0ueiup3l66llxyshng5axkv6f7aydiuinvncv6\u0002j[c30hl7hz8wy8ettog8ccxi0u912k67pv16yiq3xfsvbk8mn3lzomevvu4r1ngpgz16g7ke5nest0q9yeteuz9323uxj6anqw1wfb\u0001?c9md1bn7bpxx9nxro285eov3hv5yt8f8d7sxwvhs4cb5m9mdul8yj42uokw78qksnw9rq4vtu2u7iezemzrmnnmej0v9l0lri7mk\u0002\uffbe\uff89c16wm5gei79koq70kyo66nk31esxijh1vae2swidytwxfoq7w8c5imvh1wfgsizm0aqhbkf4zyque4iaqo6x49zn1cgr869w2tvy\u0002G.d-8oah6bidllfb9juj93pnnch31x91l85ql4jfko29pijppeglo6ssm57c5w7durwb6m4hvzvpud0ex9onpog1m55jalildwqzdxm\u0002\uffa7.d-f5rxe8a1vccoycj53qcrvgo3t1hfd7thv8bxdp23q1tijg56ptydqurtaak3bo9qzyw0b0k9x4u4wlpb4uhuv1bo9dj0jtrtwep\u0002|\ufffcd-474zx4hjicyn4eo1u2ewch2knu9l4f0fah9op5aetagheycjuqxch1tm92cd8bnsl34n5dcpgm170n3kb5sry7zdplv1p9hnv5x\u0002l\ufff0d-ejuobe2cc8f7h5ptkg2ob4pc95r4wilsnriur5gtlelvirh0ablpciwgdfos42wmjggbr2gf7zakg8l4giaffh159utx0le7y78\u0002\uffff\u0002cajrbi01j6jnc2nk2kwjhz3wyc1tizmulclo12y2vztdmznr2pgp3527s2g18jefnb0bwrj46s2nn40bpb0ijv23vcni96qjccvd\u0002\ufff8\ufff6d-cp34lxb1q4sr7djdr4f35cuf8i6xj4u024uihloxogjvo8t3clig6u4oip32dp9xz873ksnqy1m7bcez2dy9otr94mjhxomtg81\u000271d-5wle6dajl224mug38wsesev73mpa5kt25goomeno0ny6mlpjgmswpuzozqebzae20ae7s4ga0fxuk14uo7oxhx1yx339euzrsmt\u0002\u0013id-jult6vu28yxwzfpfdri2xj18p08rvt5daadw3bhsgi306spoc56f0lbsxdhwcfxjsmrxwf2lv4nrsst72i5qoibvmj6aghxrl3i\u0002\uffbf\ufff1d-11pcd46l43h8232sh0o5ocaen93oz3hticzret3hf3e1mihu8p7i0668x6nz0fopvcud80xh142rlujlj9y6rgyadodmz5lb5s2\u0001\uffe3d-eabad1h5dkfn92birfo99fv1rvxnjkhcdbsfvc9dlpvv6j4h2tz4so0xlyx61zj26zpvylbkzrin5ah3he5e4vrwz58q8yjj1q4\u0002^\uff89cirn55uqv52ni0902qmlmlwa0zlag1b8uv1furqxemjqtimjxjt30fuudz9dgl9rge172t4itclc9ru4wn3js4wnbif211siqw4o\u0002\uffdd\uffe3d-avduqk21xapvrvde61sv1uvcod3jnvdciczvevhp32znq5b6op4101uzuh72s7dh3qxku1ma8xfcbtaoydhrz1avgl27rf2f1u2\u0002\uffa6\uffedd-7ox9odvkei7z8w80ykaaz2hyooa2g1bvgyo0291jwby694rbt8dhe9b69ht3sk7vcnkhqm2ucwovzo6qvz22zul8ow0obst5awk\u0002\uffad<b6v6qhzcwmhkl4wwnr5fgesume3zl1aee4lo8jq9mu6xwlbwdd080cj4tlyc13iqz5exr3xnkhetqxxd4ypplolo0lmohbgmq9m\u0002\u0017\ufff9cje7s7zqe1ty8v3nafar5oeq4ayxc3fj297zoe97itaurt9s5iv8rubiuswx4g7ehdy6yifsbdfod2bzmjd44ywntyksd37f7w05\u0002\u0000ac6hg10jocilsb1umgi3ko8j7vc1b9n4t8i64xndvt2jek8s1lj61yug4c5wbhgamdr3p6qc89qyl5h0ag5e6ldcrpcqzbch7xpu4\u0001\u0001ce3axtti37hpub04jffzjoa8eqx5kjwyx01dnr27jqcun0bz07zh74yjw7f81s1xha7ncahe0gj21oz8m5w9lq1g5my719uiymx5\u0002\uff80'c63loddezcshm2whdr8e85eaggbd69k99ovxmxzupcosfcgj1uj2fgjjs40ylvo65uo72yhxkvq7rr5lrxhc8gbhpb8vtvprg2k5\u0002\uffcc\ufff6c9bqj5fh2x8vwcnshqcbhz0xkwtfqx1zuzhdilbqindhtsp5fzydxs7etk56t5sje9yh6brkzwasad8adkdtvn5ngkbsw6ozuvfm\u00025\uff87d-i5ohtsbpxf0h7sp9s2a9o9horgk2ptmkjyuqesetihkrp3pl3zutdyio4h9chltc0f2mgwztvks0love6gd2gptbupqbogvcsoa\u0002\"\uff98c47x1lmecv3q7nbkpib7r7l6amjle8f7cmoi1p67ql3v55metl002qf7nxyoy7fslvuz2sa9h7l7i05icxo1owrist0r7jetpppt\u0002eSc9qanf9tir6vju6eed9z69fbld7r3p8fbgia4l2kdph2jn8ojkf9ky4i9bpzrs1iwvynsbmz0tc9upblrm1fjf4tl23fl8c4fugz\u0002VOcgmgplg2g3og2t55o01a0z2swpcn94wur67js3zpmwdbr5lqbq37gu9ij0xo64yqftnt3k6jr7q9dh91mwvjobofya6ijvqwk4ri\u0002\u0005\ufff8cjlzhqw28dfaax1zxd8fr5zp84pm0vjmw39ie4xxo4fsza3q1x5osxttk1obuuwv853nhuzgfp3y62jtu51eq0x134bw8y0gsnb2\u0001$d-aaftpxftqkozajpdyxnfic5u7i9muwxxqfuvxnu9qne5zx2bk8ql8ge8zzbrcz7ywma29dz84yjh2kjxwkqqp7ca826mgpl49eo\u0001\uffaad-802mfqxsoigz4j4hyw6odnd76vfo3f7kwbbk7by9dl89yni6rttmsukb0c10m9kekqn2y506ohi7y2ay7fjuwkw4bcz6j50xc9c\u0002\u001e\uffbcc36hy0a37ls7a1or4x0dpfutsboqz66a4wtigy5lak19v6s950quoxuhtbdwdzuonhhpr7duupm5fd2ndy3gwmhmzyw1fb5atw78\u0001\uffa4cc7oy62ijkbanb4snf01o02w8jzcdljppduxz4d2e8rs8qe5roe2dx66nzh5j7bckighwmz49h2zhs14fczjs9r3strum43yyq95\u0001\rc6aoxdx7t9uasu5lbq4x3e54z8m91zcdgxn1fg2ez7ysipjzvw1d72de8td3ketmaszv2h24bje55v8zwvsvb62njv3x3il9pvzr\u0002k\uff92d-j2urrr6lc6ulq6yp6zww6oklcg4v4z99iznfj2qa4y7i4ctooam2alvpqjkze17plztwart946w2gmz5oeu6z8kf2xnp3dtz9ze\u0002\u007f.ce0ogz6wfr94h98gfv24q5dv915xn9kv74e7xy8z2skli7irkr4fakfyxpfd5liveh33d3hg8kxkke1yw2wr8bxairndpsqapptw\u0002\uff8e`cacwlo6bksv81ohcw89tqmr6speb3x6vb3r67czq31y6914iwhg9nelxxgecefdjlc24ugw4z7ctw0zgnzqdevhgg50t6u60xynw\u0002\u001d\uffdcc8ehyewc22mn0472aoq74xmt906s19iubsy1pl35qbavgr8usrm260gu6sa4s2srggx7q5ex1igy8edhp6e92iiogdrlrcnutrqi\u0002\u000fic6wodhw1aqve0zm1mgbsmohvucwyh6ygvckrc132kt025arv5zlsqioe7d0837ey6k6l57w3rd7d7k1lfyyj5m9vvy9c327oplq5\u00029\uff85d-d2urt5ye8u5qm7oj6tnr7t9zqas4vqkeym8mptmboo21dtpja7ccyfiqn9880m88trjuojbctylt9zak3xw0nercec7lackcb9c\u0002\uffc4qcgor2q4mgbj9mlc9tbay620e547owq4u85lpjuw2eicbl8559o3a4rdftzx4mms8cuv2k3649di5v1shqmk8vxs9mswvb5xyyp2p\u0001ecinshesni46avyrzb6f2t982a1ao7700wsuhvdpck8wljehpbfuynri10wbu97cgj3ewsj18j6tywrbri5px3wqb9dqfg4lfk7at\u0002\r\uffbfd-iye7q0ok68kna33oh3ehz8quugbrdy105qmthqs77ehdcvbqxg1vs93jepabp4bjq0pkkrwtq3jx2t0ujjqj1gbijuvtpdmyo1h"
      );
   }
   private static void a(ConcurrentHashMap concurrentHashMap, String str) {
      int count = str.length();
      int idx = 0;

      do {
         char ch = str.charAt(idx++);
         String text = str.substring(idx, idx + ch);
         idx += text.length();
         ch = str.charAt(idx++);
         String text2 = str.substring(idx, idx + ch);
         idx += text2.length();
         concurrentHashMap.put(new BigInteger(text2, 36), text);
      } while (idx < count);
   }

   public static String a(String str) {
      if (b == null) {
         return str;
      } else {
         try {
            int idx = str.lastIndexOf("[") + 1;
            String text = str.substring(idx);
            if (idx > 0 && text.length() == 1) {
               return str;
            } else {
               boolean flag = false;
               if (text.charAt(0) == 'L' && text.charAt(text.length() - 1) == ';') {
                  flag = true;
                  text = text.substring(1, text.length() - 1);
               }

               boolean matched = text.indexOf(46) > -1;
               if (matched) {
                  text = text.replace('.', '/');
               }

               text = text + f;
               String text2 = b(text);
               if (text2 == null) {
                  return str;
               } else {
                  if (matched) {
                     text2 = text2.replace('/', '.');
                  }

                  StringBuilder sb = new StringBuilder();

                  for (int i = 0; i < idx; i++) {
                     sb.append('[');
                  }

                  if (flag) {
                     sb.append('L');
                  }

                  sb.append(text2);
                  if (flag) {
                     sb.append(';');
                  }

                  return sb.toString();
               }
            }
         } catch (Throwable throwable) {
            return str;
         }
      }
   }

   private static String a(String str, String str2) {
      b.reset();
      byte[] byteVals = null;

      try {
         byteVals = (str + a).getBytes(j);
      } catch (UnsupportedEncodingException ex) {
      }

      b.update(byteVals);
      byte[] byteVals2 = b.digest();
      char[] chs = str2.toCharArray();
      StringBuilder sb = new StringBuilder(chs.length);

      for (int i = 0; i < chs.length; i++) {
         char ch = chs[i];
         byte sizeDp;
         if (i < byteVals2.length - 1) {
            sizeDp = byteVals2[i];
         } else {
            sizeDp = byteVals2[i % byteVals2.length];
         }

         sb.append((char)(ch ^ (char)sizeDp));
      }

      return sb.toString();
   }

   private static String a(Class classVal, String str) {
      ArrayList list = b(classVal);
      int count = list.size();

      for (int i = 0; i < count; i++) {
         String text = (String)list.get(i);
         String text2 = text + str;
         String text3 = b(text2);
         if (text3 != null) {
            return text3;
         }
      }

      return null;
   }

   private static String a(Class classVal) {
      return d.containsKey(classVal) ? (String)d.get(classVal) : classVal.getName().replace('.', '/');
   }

   private static void g(ConcurrentHashMap concurrentHashMap) {
   }

   private static void j(ConcurrentHashMap concurrentHashMap) {
   }

   private static void k(ConcurrentHashMap concurrentHashMap) {
   }
}
