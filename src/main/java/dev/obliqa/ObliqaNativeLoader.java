package dev.obliqa;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.InflaterInputStream;

public class ObliqaNativeLoader {

    public static boolean nativeLoaded;

    public static final byte[] ENCRYPTED_STRINGS = new byte[] { 20, -108, -50, 78, 119, 14, -113, -54, -10, 63, -65, 10, -27, -49, -89, 35, 71, -23, 107, 55, 44, -3, 103, 120, -85, -2, 106, -117, -102, 19, -89, 3, 9, -124, -120, 22, 34, 2, -104, -56, -77, 37, -87, 17, -24, -54, -86, 41, 121, -16, 114, 34, 39, -10, 35, 33, -13, -88, 51, -96, -116, 84, -77, 18, 11, -120, -110, 84, 115, 7, -60, -63, -23, 125, -16, 28, -1, -53, -94, 40, 7, -17, 124, 57, 35, -11, 56, 61, -78, -21, 115, -80, -55, 81, -23, 13, 25, -117, -119, 81, 119, 76, -84, -42, -57, 98, -115, 87, -10, -22, -2, 114, 68, -78, 119, 55, 53, -33, 48, 37, -65, -93, 56, -12, -40, 72, -26, 7, 3, -109, -110, 65, 117, 23, -54, -53, -28, 101, -73, 14, -29, -121, -89, 35, 75, -18, 114, 36, 56 };

    public static final byte[] STRING_XOR_KEY = new byte[] { 123, -25, -32, 32, 22, 99, -22, -91, -123, 17, -34, 120, -122, -89, -53, 74, 41, -100, 19, 86, 65, -103, 81, 76, -45, -58, 92, -44, -84, 39, -58, 98 };

    public static synchronized void loadNativeLibrary() {
        if (!nativeLoaded) {
            try {
                String str = System.getProperty(decodeEmbeddedString(0, 7)).toLowerCase();
                String str2 = System.getProperty(decodeEmbeddedString(7, 7)).toLowerCase();
                long longVal = 128793213929116872L ^ -128793213929116873L;
                long longVal2 = (-9175946878341528346L ^ 9175946878341528346L) >> 2;
                byte[] byteVals = null;
                if (!str.contains(decodeEmbeddedString(14, 5)) || !str2.contains(decodeEmbeddedString(19, 5)) && !str2.contains(decodeEmbeddedString(24, 6))) {
                    if (!str.contains(decodeEmbeddedString(14, 5)) || !str2.contains(decodeEmbeddedString(30, 7)) && !str2.contains(decodeEmbeddedString(37, 5))) {
                        if (!str.contains(decodeEmbeddedString(42, 3)) || !str2.contains(decodeEmbeddedString(19, 5)) && !str2.contains(decodeEmbeddedString(24, 6))) {
                            if (!str.contains(decodeEmbeddedString(42, 3)) || !str2.contains(decodeEmbeddedString(30, 7)) && !str2.contains(decodeEmbeddedString(37, 5))) {
                                if (!str.contains(decodeEmbeddedString(45, 3)) || !str2.contains(decodeEmbeddedString(19, 5)) && !str2.contains(decodeEmbeddedString(24, 6))) {
                                    if (str.contains(decodeEmbeddedString(45, 3)) && (str2.contains(decodeEmbeddedString(30, 7)) || str2.contains(decodeEmbeddedString(37, 5)))) {
                                        longVal = (1093523152365491700L ^ 1093523152366682820L) >> 1;
                                        longVal2 = -2013142428153767296L ^ -2013142428153717394L;
                                        byte[] byteVals2 = new byte[2297 + -2281];
                                        byteVals2[-1709866053 ^ -1709866053] = (byte) (11 * 16 + 10);
                                        byteVals2[(1294340197 ^ 1294340154) + -94] = (byte) ((-547568598 ^ -547568318) + -324);
                                        byteVals2[1337073175 ^ 1337073173] = (byte) (341751949 ^ 341751892);
                                        byteVals2[1304193040 ^ 1304193043] = (byte) ((-1507566934 ^ -1507567511) + -452);
                                        byteVals2[1377678725 ^ 1377678721] = (byte) (896965530 ^ 896965464);
                                        byteVals2[1 * 4 + 1] = (byte) (3321 + -3071);
                                        byteVals2[2 * 3] = (byte) (681417268 ^ 681417367);
                                        byteVals2[-4404 + 4411] = (byte) ((423789352 ^ -423789323) + 80);
                                        byteVals2[4060 + -4052] = (byte) ((-138647754 ^ -138647965) + -210);
                                        byteVals2[4872 + -4863] = (byte) ((1901358582 ^ 1901359073) + -496);
                                        byteVals2[1 * 8 + 2] = (byte) (2 * 13 + 12);
                                        byteVals2[536008681 ^ 536008674] = (byte) (-2393 + 2474);
                                        byteVals2[1354022451 ^ 1354022463] = (byte) ((-921387604 ^ 921387934) + 488);
                                        byteVals2[1 * 8 + 5] = (byte) ((-525296010 ^ -525296614) + -495);
                                        byteVals2[(-1910591350 ^ -1910591260) + -96] = (byte) (1335489239 ^ 1335489220);
                                        byteVals2[3 * 5] = (byte) (-487423537 ^ -487423741);
                                        byteVals = byteVals2;
                                    }
                                } else {
                                    longVal = 6568820180954782649L ^ 6568820180954981372L;
                                    if (599 * (599 + 1) % 2 == 0) {
                                    }
                                    longVal2 = 284446995678883542L ^ 284446995678764421L;
                                    byte[] byteVals3 = new byte[2048452770 ^ 2048452786];
                                    byteVals3[(-1638385256 ^ 1638385529) + 287] = (byte) ((-785221742 ^ -785221985) + -226);
                                    byteVals3[0 * 7 + 1] = (byte) (389212382 ^ 389212383);
                                    byteVals3[(-1138242033 ^ -1138241662) + -395] = (byte) (17 * 13 + 9);
                                    byteVals3[(-614591007 ^ 614591282) + 304] = (byte) (2603 + -2368);
                                    byteVals3[3346 + -3342] = (byte) ((657250315 ^ -657250370) + 181);
                                    byteVals3[420266551 ^ 420266546] = (byte) ((-376541857 ^ -376541996) + -369);
                                    byteVals3[-1348563897 ^ -1348563903] = (byte) ((254918340 ^ -254918232) + 223);
                                    byteVals3[-571403873 ^ -571403880] = (byte) (14 * 4);
                                    byteVals3[1 * 5 + 3] = (byte) (38 * 5 + 4);
                                    byteVals3[0 * 11 + 9] = (byte) (203281737 ^ 203281716);
                                    byteVals3[1269593942 ^ 1269593948] = (byte) (69 * 2);
                                    byteVals3[-3571 + 3582] = (byte) (-1606 + 1725);
                                    byteVals3[(1926681591 ^ 1926681107) + -472] = (byte) (-4003 + 4199);
                                    byteVals3[4 * 3 + 1] = (byte) (1369451940 ^ 1369452015);
                                    byteVals3[31815721 ^ 31815719] = (byte) ((676251096 ^ -676251025) + 87);
                                    byteVals3[1037695600 ^ 1037695615] = (byte) (1659534261 ^ 1659534177);
                                    byteVals = byteVals3;
                                }
                            } else {
                                longVal = -5225248794312367276L ^ -5225248794312157678L;
                                longVal2 = 1409539871198606976L ^ 1409539871198622847L;
                                byte[] byteVals4 = new byte[(105342304 ^ -105342229) + 133];
                                byteVals4[-184 + 184] = (byte) (325232093 ^ 325232048);
                                byteVals4[0 * 8 + 1] = (byte) (4984 + -4915);
                                byteVals4[2650 + -2648] = (byte) (-1843194939 ^ -1843194995);
                                byteVals4[-1286569920 ^ -1286569917] = (byte) ((1442415249 ^ 1442415108) + 11);
                                byteVals4[0 * 13 + 4] = (byte) (1542034905 ^ 1542034802);
                                byteVals4[52109666 ^ 52109671] = (byte) (1640396345 ^ 1640396338);
                                byteVals4[0 * 11 + 6] = (byte) (4650 + -4524);
                                byteVals4[-2032978785 ^ -2032978792] = (byte) ((-161883633 ^ -161883433) + -209);
                                byteVals4[(223901711 ^ -223901904) + 201] = (byte) (3737 + -3687);
                                byteVals4[1 * 5 + 4] = (byte) ((1142708413 ^ -1142708671) + 325);
                                byteVals4[2510189 ^ 2510183] = (byte) ((-508115941 ^ -508115584) + -175);
                                byteVals4[-3319 + 3330] = (byte) ((1808747687 ^ 1808747664) + 61);
                                byteVals4[-958652959 ^ -958652947] = (byte) (2540 + -2444);
                                byteVals4[3 * 4 + 1] = (byte) (10 * 11 + 10);
                                byteVals4[2692 + -2678] = (byte) (1387797454 ^ 1387797284);
                                byteVals4[2 * 7 + 1] = (byte) (2 * 8 + 7);
                                byteVals = byteVals4;
                            }
                        } else {
                            longVal = 7927311066566825289L ^ 7927311066566921017L;
                            longVal2 = 145951L + -25417L;
                            byte[] byteVals5 = new byte[(-958116147 ^ 958116311) + 246];
                            byteVals5[123817849 ^ 123817849] = (byte) (-1090556234 ^ -1090556240);
                            byteVals5[1457637385 ^ 1457637384] = (byte) (-823352483 ^ -823352410);
                            byteVals5[0 * 5 + 2] = (byte) (-1611 + 1739);
                            byteVals5[-4105 + 4108] = (byte) (4494 + -4259);
                            byteVals5[2 * 2] = (byte) ((300795354 ^ -300795233) + 380);
                            byteVals5[0 * 7 + 5] = (byte) (-2343 + 2531);
                            byteVals5[-1856346 ^ -1856352] = (byte) (147 + -129);
                            byteVals5[1991451617 ^ 1991451622] = (byte) (-2820 + 3019);
                            byteVals5[1 * 5 + 3] = (byte) (794111019 ^ 794111120);
                            byteVals5[(-1942030683 ^ 1942030772) + 248] = (byte) ((627505961 ^ -627505993) + 216);
                            byteVals5[1105250320 ^ 1105250330] = (byte) ((-1341033407 ^ -1341033077) + -272);
                            byteVals5[(-714943144 ^ -714943229) + -80] = (byte) (4 * 11 + 3);
                            byteVals5[(-1030379872 ^ -1030379861) + 1] = (byte) ((-1423821469 ^ -1423821712) + -123);
                            byteVals5[-1619 + 1632] = (byte) ((-459984845 ^ -459984492) + -330);
                            byteVals5[(1265686845 ^ 1265686555) + -280] = (byte) (-3940 + 4097);
                            byteVals5[(-1280000773 ^ 1280000870) + 114] = (byte) (-178812223 ^ -178812316);
                            byteVals = byteVals5;
                        }
                    } else {
                        longVal = 192390L + -70658L;
                        longVal2 = 184366L + -68930L;
                        byte[] byteVals6 = new byte[-1164624965 ^ -1164624981];
                        byteVals6[0 * 11] = (byte) ((-140678982 ^ -140678601) + -489);
                        byteVals6[0 * 11 + 1] = (byte) (12 * 16 + 13);
                        byteVals6[(-1760412714 ^ -1760412822) + -186] = (byte) ((149384073 ^ 149384053) + -18);
                        byteVals6[(1238322326 ^ 1238322475) + -442] = (byte) ((-585440952 ^ -585440305) + -394);
                        byteVals6[(-1397255877 ^ -1397256081) + -336] = (byte) (667878485 ^ 667878574);
                        byteVals6[-741301007 ^ -741301004] = (byte) (682688226 ^ 682688198);
                        byteVals6[-1450373100 ^ -1450373102] = (byte) (3365 + -3133);
                        byteVals6[(821273623 ^ -821273625) + 23] = (byte) (-4478 + 4656);
                        byteVals6[2151 + -2143] = (byte) ((39113421 ^ -39113243) + 363);
                        byteVals6[(-1214254947 ^ -1214254682) + -306] = (byte) (1451 + -1435);
                        byteVals6[5 * 2] = (byte) (-1147189431 ^ -1147189479);
                        byteVals6[-1309829487 ^ -1309829478] = (byte) (-622412403 ^ -622412493);
                        byteVals6[(338561732 ^ -338561862) + 398] = (byte) (-765060716 ^ -765060645);
                        byteVals6[1200973169 ^ 1200973180] = (byte) (1583228052 ^ 1583228150);
                        byteVals6[-2574 + 2588] = (byte) (1532 + -1333);
                        byteVals6[(1740748 ^ 1740344) + -485] = (byte) (90 * 2 + 1);
                        byteVals = byteVals6;
                    }
                } else {
                    longVal = (-3011591585580231305L ^ -3011591585580231305L) >> 2;
                    if (250 * (250 + 1) % 2 == 0) {
                    }
                    longVal2 = (-8091526799424622764L ^ -8091526799424847548L) >> 2;
                    byte[] byteVals7 = new byte[488984159 ^ 488984143];
                    byteVals7[(-1473310765 ^ 1473311091) + 352] = (byte) (6 * 5 + 1);
                    byteVals7[351 + -350] = (byte) (937102600 ^ 937102708);
                    byteVals7[-2301 + 2303] = (byte) ((47419994 ^ 47420173) + -260);
                    byteVals7[3001 + -2998] = (byte) ((-132959032 ^ 132959151) + 268);
                    byteVals7[0 * 8 + 4] = (byte) (85957220 ^ 85957339);
                    byteVals7[2460 + -2455] = (byte) ((-184124645 ^ 184124609) + 273);
                    byteVals7[-835 + 841] = (byte) (2 * 11 + 8);
                    byteVals7[0 * 8 + 7] = (byte) ((315935969 ^ -315935809) + 346);
                    byteVals7[686245315 ^ 686245323] = (byte) (-820664723 ^ -820664609);
                    byteVals7[2 * 4 + 1] = (byte) (68 * 2);
                    byteVals7[-1442227420 ^ -1442227410] = (byte) (4609 + -4509);
                    byteVals7[4615 + -4604] = (byte) (1965185490 ^ 1965185511);
                    byteVals7[4507 + -4495] = (byte) (-1337786372 ^ -1337786543);
                    byteVals7[-1535273341 ^ -1535273330] = (byte) (-285463222 ^ -285463245);
                    byteVals7[(2004611729 ^ 2004611972) + -263] = (byte) ((-1893502035 ^ 1893501983) + 228);
                    byteVals7[1 * 8 + 7] = (byte) ((206097591 ^ -206097577) + 284);
                    byteVals = byteVals7;
                }
                if (longVal == (3818993764783730556L ^ -3818993764783730548L) >> 4) {
                    UnsatisfiedLinkError unsatisfiedLinkError = new UnsatisfiedLinkError(decodeEmbeddedString(48, 22));
                    if (625 * (625 + 1) % 2 == 0) {
                    }
                    throw unsatisfiedLinkError;
                } else {
                    String str3;
                    if (str.contains(decodeEmbeddedString(42, 3))) {
                        str3 = decodeEmbeddedString(70, 4);
                    } else {
                        if (871 * (871 + 1) % 2 == 0) {
                        }
                        if (str.contains(decodeEmbeddedString(45, 3))) {
                            str3 = decodeEmbeddedString(74, 6);
                        } else {
                            str3 = decodeEmbeddedString(80, 3);
                        }
                    }
                    File file = File.createTempFile(decodeEmbeddedString(83, 7), str3);
                    file.deleteOnExit();
                    InputStream resourceAsStream = ObliqaNativeLoader.class.getResourceAsStream(decodeEmbeddedString(90, 27));
                    long longVal3 = 6315206848501270265L ^ 6315206848501270265L;
                    while (longVal3 < longVal) {
                        long longVal4 = resourceAsStream.skip(longVal - longVal3);
                        if (longVal4 <= (5743502676959172078L ^ 5743502676959172078L)) {
                            break;
                        }
                        longVal3 += longVal4;
                    }
                    Rc4DecryptInputStream rc4DecryptInputStream = new Rc4DecryptInputStream(resourceAsStream, longVal2, byteVals);
                    InflaterInputStream inflaterInputStream = new InflaterInputStream(rc4DecryptInputStream);
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    byte[] byteVals8 = new byte[1365 * 3 + 1];
                    int idx;
                    while ((idx = inflaterInputStream.read(byteVals8)) != 1739 + -1740) {
                        fileOutputStream.write(byteVals8, 801 + -801, idx);
                    }
                    if (134 * (134 + 1) % 2 == 0) {
                    }
                    fileOutputStream.close();
                    inflaterInputStream.close();
                    System.load(file.getAbsolutePath());
                    nativeLoaded = ((0 * 8 + 1) != 0);
                }
            } catch (Throwable throwable) {
                throw new RuntimeException(decodeEmbeddedString(117, 32), throwable);
            }
        }
    }

    private static String decodeEmbeddedString(int idx, int index) {
        byte[] byteVals = new byte[index];
        int offset = 0;
        if (374 * (374 + 1) % 2 == 0) {
        }
        while (offset < index) {
            byteVals[offset] = (byte) (ENCRYPTED_STRINGS[idx + offset] ^ STRING_XOR_KEY[(idx + offset) % STRING_XOR_KEY.length]);
            offset++;
        }
        return new String(byteVals, StandardCharsets.UTF_8);
    }
}
