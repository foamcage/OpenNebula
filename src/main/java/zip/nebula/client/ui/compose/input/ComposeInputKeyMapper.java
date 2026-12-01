package zip.nebula.client.ui.compose.input;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.pointer.PointerButton;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;

import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
public final class ComposeInputKeyMapper {
   public static final Map MOUSE_BUTTON_MASKS;
   public static final Map MODIFIER_KEY_PAIRS;

   public static final int glfwKeyToAwtKeyCode(int idx) {
      return switch (idx) {
         case 32 -> ' ';
         case 39 -> '\u00de';
         case 44 -> ',';
         case 45 -> '-';
         case 46 -> '.';
         case 47 -> '/';
         case 48 -> '0';
         case 49 -> '1';
         case 50 -> '2';
         case 51 -> '3';
         case 52 -> '4';
         case 53 -> '5';
         case 54 -> '6';
         case 55 -> '7';
         case 56 -> '8';
         case 57 -> '9';
         case 59 -> ';';
         case 61 -> '=';
         case 65 -> 'A';
         case 66 -> 'B';
         case 67 -> 'C';
         case 68 -> 'D';
         case 69 -> 'E';
         case 70 -> 'F';
         case 71 -> 'G';
         case 72 -> 'H';
         case 73 -> 'I';
         case 74 -> 'J';
         case 75 -> 'K';
         case 76 -> 'L';
         case 77 -> 'M';
         case 78 -> 'N';
         case 79 -> 'O';
         case 80 -> 'P';
         case 81 -> 'Q';
         case 82 -> 'R';
         case 83 -> 'S';
         case 84 -> 'T';
         case 85 -> 'U';
         case 86 -> 'V';
         case 87 -> 'W';
         case 88 -> 'X';
         case 89 -> 'Y';
         case 90 -> 'Z';
         case 91 -> '[';
         case 92 -> '\\';
         case 93 -> ']';
         case 96 -> '\u00c0';
         case 256 -> '\u001b';
         case 257 -> '\n';
         case 258 -> '\t';
         case 259 -> '\b';
         case 260 -> '\u009b';
         case 261 -> '\u007f';
         case 262 -> '\'';
         case 263 -> '%';
         case 264 -> '(';
         case 265 -> '&';
         case 266 -> '!';
         case 267 -> '"';
         case 268 -> '$';
         case 269 -> '#';
         case 280 -> '\u0014';
         case 281 -> '\u0091';
         case 282 -> '\u0090';
         case 283 -> '\u009a';
         case 284 -> '\u0013';
         case 290 -> 'p';
         case 291 -> 'q';
         case 292 -> 'r';
         case 293 -> 's';
         case 294 -> 't';
         case 295 -> 'u';
         case 296 -> 'v';
         case 297 -> 'w';
         case 298 -> 'x';
         case 299 -> 'y';
         case 300 -> 'z';
         case 301 -> '{';
         case 302 -> '\uf000';
         case 303 -> '\uf001';
         case 304 -> '\uf002';
         case 305 -> '\uf003';
         case 306 -> '\uf004';
         case 307 -> '\uf005';
         case 308 -> '\uf006';
         case 309 -> '\uf007';
         case 310 -> '\uf008';
         case 311 -> '\uf009';
         case 312 -> '\uf00a';
         case 313 -> '\uf00b';
         case 320 -> '`';
         case 321 -> 'a';
         case 322 -> 'b';
         case 323 -> 'c';
         case 324 -> 'd';
         case 325 -> 'e';
         case 326 -> 'f';
         case 327 -> 'g';
         case 328 -> 'h';
         case 329 -> 'i';
         case 340 -> '\u0010';
         case 341 -> '\u0011';
         case 342 -> '\u0012';
         case 344 -> '\u0010';
         case 345 -> '\u0011';
         case 346 -> '\u0012';
         default -> '\u0000';
      };
   }

   private static final Map<Long, Integer> COMPOSE_KEY_TO_GLFW = buildComposeKeyToGlfwMap();

   private static Map<Long, Integer> buildComposeKeyToGlfwMap() {
      java.util.HashMap<Long, Integer> map = new java.util.HashMap<>(128);
      map.put(ComposeKeys.A, 65);
      map.put(ComposeKeys.B, 66);
      map.put(ComposeKeys.C, 67);
      map.put(ComposeKeys.D, 68);
      map.put(ComposeKeys.E, 69);
      map.put(ComposeKeys.F, 70);
      map.put(ComposeKeys.G, 71);
      map.put(ComposeKeys.H, 72);
      map.put(ComposeKeys.I, 73);
      map.put(ComposeKeys.J, 74);
      map.put(ComposeKeys.K, 75);
      map.put(ComposeKeys.L, 76);
      map.put(ComposeKeys.M, 77);
      map.put(ComposeKeys.N, 78);
      map.put(ComposeKeys.O, 79);
      map.put(ComposeKeys.P, 80);
      map.put(ComposeKeys.Q, 81);
      map.put(ComposeKeys.R, 82);
      map.put(ComposeKeys.S, 83);
      map.put(ComposeKeys.T, 84);
      map.put(ComposeKeys.U, 85);
      map.put(ComposeKeys.V, 86);
      map.put(ComposeKeys.W, 87);
      map.put(ComposeKeys.X, 88);
      map.put(ComposeKeys.Y, 89);
      map.put(ComposeKeys.Z, 90);
      map.put(ComposeKeys.Zero, 48);
      map.put(ComposeKeys.One, 49);
      map.put(ComposeKeys.Two, 50);
      map.put(ComposeKeys.Three, 51);
      map.put(ComposeKeys.Four, 52);
      map.put(ComposeKeys.Five, 53);
      map.put(ComposeKeys.Six, 54);
      map.put(ComposeKeys.Seven, 55);
      map.put(ComposeKeys.Eight, 56);
      map.put(ComposeKeys.Nine, 57);
      map.put(ComposeKeys.Spacebar, 32);
      map.put(ComposeKeys.Comma, 44);
      map.put(ComposeKeys.Period, 46);
      map.put(ComposeKeys.Semicolon, 59);
      map.put(ComposeKeys.Equals, 61);
      map.put(ComposeKeys.Minus, 45);
      map.put(ComposeKeys.Slash, 47);
      map.put(ComposeKeys.Backslash, 92);
      map.put(ComposeKeys.LeftBracket, 91);
      map.put(ComposeKeys.RightBracket, 93);
      map.put(ComposeKeys.Grave, 96);
      map.put(ComposeKeys.Apostrophe, 39);
      map.put(ComposeKeys.Tab, 258);
      map.put(ComposeKeys.Enter, 257);
      map.put(ComposeKeys.Backspace, 259);
      map.put(ComposeKeys.Insert, 260);
      map.put(ComposeKeys.Delete, 261);
      map.put(ComposeKeys.MoveHome, 268);
      map.put(ComposeKeys.MoveEnd, 269);
      map.put(ComposeKeys.PageUp, 266);
      map.put(ComposeKeys.PageDown, 267);
      map.put(ComposeKeys.DirectionUp, 265);
      map.put(ComposeKeys.DirectionDown, 264);
      map.put(ComposeKeys.DirectionLeft, 263);
      map.put(ComposeKeys.DirectionRight, 262);
      map.put(ComposeKeys.CapsLock, 280);
      map.put(ComposeKeys.ScrollLock, 281);
      map.put(ComposeKeys.NumLock, 282);
      map.put(ComposeKeys.PrintScreen, 283);
      map.put(ComposeKeys.Break, 284);
      map.put(ComposeKeys.F1, 290);
      map.put(ComposeKeys.F2, 291);
      map.put(ComposeKeys.F3, 292);
      map.put(ComposeKeys.F4, 293);
      map.put(ComposeKeys.F5, 294);
      map.put(ComposeKeys.F6, 295);
      map.put(ComposeKeys.F7, 296);
      map.put(ComposeKeys.F8, 297);
      map.put(ComposeKeys.F9, 298);
      map.put(ComposeKeys.F10, 299);
      map.put(ComposeKeys.F11, 300);
      map.put(ComposeKeys.F12, 301);
      map.put(ComposeKeys.NumPad0, 320);
      map.put(ComposeKeys.NumPad1, 321);
      map.put(ComposeKeys.NumPad2, 322);
      map.put(ComposeKeys.NumPad3, 323);
      map.put(ComposeKeys.NumPad4, 324);
      map.put(ComposeKeys.NumPad5, 325);
      map.put(ComposeKeys.NumPad6, 326);
      map.put(ComposeKeys.NumPad7, 327);
      map.put(ComposeKeys.NumPad8, 328);
      map.put(ComposeKeys.NumPad9, 329);
      map.put(ComposeKeys.NumPadDivide, 331);
      map.put(ComposeKeys.NumPadMultiply, 332);
      map.put(ComposeKeys.NumPadSubtract, 333);
      map.put(ComposeKeys.NumPadAdd, 334);
      map.put(ComposeKeys.NumPadDot, 330);
      map.put(ComposeKeys.NumPadEnter, 335);
      map.put(ComposeKeys.NumPadEquals, 336);
      map.put(ComposeKeys.ShiftLeft, 340);
      map.put(ComposeKeys.ShiftRight, 344);
      map.put(ComposeKeys.CtrlLeft, 341);
      map.put(ComposeKeys.CtrlRight, 345);
      map.put(ComposeKeys.AltLeft, 342);
      map.put(ComposeKeys.AltRight, 346);
      map.put(ComposeKeys.MetaLeft, 343);
      map.put(ComposeKeys.MetaRight, 347);
      map.put(ComposeKeys.Escape, 256);
      map.put(ComposeKeys.Menu, 348);
      return map;
   }

   public static final int composeKeyToGlfwKey(long composeKey) {
      return COMPOSE_KEY_TO_GLFW.getOrDefault(composeKey, -2);
   }

   public static final long glfwKeyToComposeKey(int idx) {
      return switch (idx) {
         case 32 -> ComposeKeys.Spacebar;
         case 39 -> ComposeKeys.Apostrophe;
         case 44 -> ComposeKeys.Comma;
         case 45 -> ComposeKeys.Minus;
         case 46 -> ComposeKeys.Period;
         case 47 -> ComposeKeys.Slash;
         case 48 -> ComposeKeys.Zero;
         case 49 -> ComposeKeys.One;
         case 50 -> ComposeKeys.Two;
         case 51 -> ComposeKeys.Three;
         case 52 -> ComposeKeys.Four;
         case 53 -> ComposeKeys.Five;
         case 54 -> ComposeKeys.Six;
         case 55 -> ComposeKeys.Seven;
         case 56 -> ComposeKeys.Eight;
         case 57 -> ComposeKeys.Nine;
         case 59 -> ComposeKeys.Semicolon;
         case 61 -> ComposeKeys.Equals;
         case 65 -> ComposeKeys.A;
         case 66 -> ComposeKeys.B;
         case 67 -> ComposeKeys.C;
         case 68 -> ComposeKeys.D;
         case 69 -> ComposeKeys.E;
         case 70 -> ComposeKeys.F;
         case 71 -> ComposeKeys.G;
         case 72 -> ComposeKeys.H;
         case 73 -> ComposeKeys.I;
         case 74 -> ComposeKeys.J;
         case 75 -> ComposeKeys.K;
         case 76 -> ComposeKeys.L;
         case 77 -> ComposeKeys.M;
         case 78 -> ComposeKeys.N;
         case 79 -> ComposeKeys.O;
         case 80 -> ComposeKeys.P;
         case 81 -> ComposeKeys.Q;
         case 82 -> ComposeKeys.R;
         case 83 -> ComposeKeys.S;
         case 84 -> ComposeKeys.T;
         case 85 -> ComposeKeys.U;
         case 86 -> ComposeKeys.V;
         case 87 -> ComposeKeys.W;
         case 88 -> ComposeKeys.X;
         case 89 -> ComposeKeys.Y;
         case 90 -> ComposeKeys.Z;
         case 91 -> ComposeKeys.LeftBracket;
         case 92 -> ComposeKeys.Backslash;
         case 93 -> ComposeKeys.RightBracket;
         case 96 -> ComposeKeys.Grave;
         case 256 -> ComposeKeys.Escape;
         case 257 -> ComposeKeys.Enter;
         case 258 -> ComposeKeys.Tab;
         case 259 -> ComposeKeys.Backspace;
         case 260 -> ComposeKeys.Insert;
         case 261 -> ComposeKeys.Delete;
         case 262 -> ComposeKeys.DirectionRight;
         case 263 -> ComposeKeys.DirectionLeft;
         case 264 -> ComposeKeys.DirectionDown;
         case 265 -> ComposeKeys.DirectionUp;
         case 266 -> ComposeKeys.PageUp;
         case 267 -> ComposeKeys.PageDown;
         case 268 -> ComposeKeys.MoveHome;
         case 269 -> ComposeKeys.MoveEnd;
         case 280 -> ComposeKeys.CapsLock;
         case 281 -> ComposeKeys.ScrollLock;
         case 282 -> ComposeKeys.NumLock;
         case 283 -> ComposeKeys.PrintScreen;
         case 284 -> ComposeKeys.Break;
         case 290 -> ComposeKeys.F1;
         case 291 -> ComposeKeys.F2;
         case 292 -> ComposeKeys.F3;
         case 293 -> ComposeKeys.F4;
         case 294 -> ComposeKeys.F5;
         case 295 -> ComposeKeys.F6;
         case 296 -> ComposeKeys.F7;
         case 297 -> ComposeKeys.F8;
         case 298 -> ComposeKeys.F9;
         case 299 -> ComposeKeys.F10;
         case 300 -> ComposeKeys.F11;
         case 301 -> ComposeKeys.F12;
         case 320 -> ComposeKeys.NumPad0;
         case 321 -> ComposeKeys.NumPad1;
         case 322 -> ComposeKeys.NumPad2;
         case 323 -> ComposeKeys.NumPad3;
         case 324 -> ComposeKeys.NumPad4;
         case 325 -> ComposeKeys.NumPad5;
         case 326 -> ComposeKeys.NumPad6;
         case 327 -> ComposeKeys.NumPad7;
         case 328 -> ComposeKeys.NumPad8;
         case 329 -> ComposeKeys.NumPad9;
         case 330 -> ComposeKeys.NumPadDot;
         case 331 -> ComposeKeys.NumPadDivide;
         case 332 -> ComposeKeys.NumPadMultiply;
         case 333 -> ComposeKeys.NumPadSubtract;
         case 334 -> ComposeKeys.NumPadAdd;
         case 335 -> ComposeKeys.NumPadEnter;
         case 336 -> ComposeKeys.NumPadEquals;
         case 340 -> ComposeKeys.ShiftLeft;
         case 341 -> ComposeKeys.CtrlLeft;
         case 342 -> ComposeKeys.AltLeft;
         case 343 -> ComposeKeys.MetaLeft;
         case 344 -> ComposeKeys.ShiftRight;
         case 345 -> ComposeKeys.CtrlRight;
         case 346 -> ComposeKeys.AltRight;
         case 347 -> ComposeKeys.MetaRight;
         case 348 -> ComposeKeys.Menu;
         default -> ComposeKeys.Unknown;
      };
   }

   public static final int pointerButtonToGlfwButton(int idx) {
      return ComposeInteraction.pointerButtonEquals(idx, ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion))
         ? 0
         : (
            ComposeInteraction.pointerButtonEquals(idx, ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion))
               ? 1
               : (
                  ComposeInteraction.pointerButtonEquals(idx, ComposeUiReflectBridge.PointerButton$Companion_getTertiary_UOkNmuc(PointerButton.Companion))
                     ? 2
                     : (
                        ComposeInteraction.pointerButtonEquals(idx, ComposeUiReflectBridge.PointerButton$Companion_getBack_UOkNmuc(PointerButton.Companion))
                           ? 3
                           : (
                              ComposeInteraction.pointerButtonEquals(idx, ComposeUiReflectBridge.PointerButton$Companion_getForward_UOkNmuc(PointerButton.Companion))
                                 ? 4
                                 : 0
                           )
                     )
               )
         );
   }

   static {
      Pair[] pairs = new Pair[]{TuplesKt.to(0, 1024), TuplesKt.to(1, 2048), TuplesKt.to(2, 4096), TuplesKt.to(3, 16384), TuplesKt.to(4, 32768)};
      MOUSE_BUTTON_MASKS = MapsKt.mutableMapOf(pairs);
      pairs = new Pair[]{TuplesKt.to(128, TuplesKt.to(341, 345)), TuplesKt.to(64, TuplesKt.to(340, 344)), TuplesKt.to(512, TuplesKt.to(342, 346))};
      MODIFIER_KEY_PAIRS = MapsKt.mutableMapOf(pairs);
   }
}
