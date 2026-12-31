package me.catcoder.sidebar.protocol;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

public class ProtocolConstants {
    public static final int MINECRAFT_1_8 = 47;
    public static final int MINECRAFT_1_9 = 107;
    public static final int MINECRAFT_1_12_2 = 340;
    public static final int MINECRAFT_1_13 = 393;
    public static final int MINECRAFT_1_13_1 = 401;
    public static final int MINECRAFT_1_13_2 = 404;
    public static final int MINECRAFT_1_14 = 477;
    public static final int MINECRAFT_1_14_1 = 480;
    public static final int MINECRAFT_1_14_2 = 485;
    public static final int MINECRAFT_1_14_3 = 490;
    public static final int MINECRAFT_1_14_4 = 498;
    public static final int MINECRAFT_1_15 = 573;
    public static final int MINECRAFT_1_15_1 = 575;
    public static final int MINECRAFT_1_15_2 = 578;

    public static final int MINECRAFT_1_16 = 735;
    public static final int MINECRAFT_1_16_1 = 736;
    public static final int MINECRAFT_1_16_2 = 751;
    public static final int MINECRAFT_1_16_3 = 753;
    public static final int MINECRAFT_1_16_4 = 754;
    public static final int MINECRAFT_1_16_5 = 754;

    public static final int MINECRAFT_1_17 = 755;
    public static final int MINECRAFT_1_17_1 = 756;

    public static final int MINECRAFT_1_18 = 757;
    public static final int MINECRAFT_1_18_1 = 757;
    public static final int MINECRAFT_1_18_2 = 758;

    public static final int MINECRAFT_1_19 = 759;

    public static final int MINECRAFT_1_19_1 = 760;
    public static final int MINECRAFT_1_19_2 = 760;

    public static final int MINECRAFT_1_19_3 = 761;

    public static final int MINECRAFT_1_19_4 = 762;

    public static final int MINECRAFT_1_20 = 763;
    public static final int MINECRAFT_1_20_1 = 763;
    public static final int MINECRAFT_1_20_2 = 764;
    public static final int MINECRAFT_1_20_3 = 765;
    public static final int MINECRAFT_1_20_4 = 765;
    public static final int MINECRAFT_1_20_5 = 766;
    public static final int MINECRAFT_1_20_6 = 766;

    public static final int MINECRAFT_1_21 = 767;

    public static final int MINECRAFT_1_21_2 = 768;
    public static final int MINECRAFT_1_21_3 = 768;
    public static final int MINECRAFT_1_21_4 = 769;
    public static final int MINECRAFT_1_21_5 = 770;

    public static final int MINECRAFT_1_21_6 = 771;
    public static final int MINECRAFT_1_21_7 = 772;
    public static final int MINECRAFT_1_21_8 = 772;

    public static final int MINECRAFT_1_21_9 = 773;
    public static final int MINECRAFT_1_21_10 = 773;

    public static final int MINECRAFT_1_21_11 = 774;

    public static final int MINECRAFT_26_1 = 775;

    public static final int MINECRAFT_26_2 = 776;

    public static final int MINECRAFT_26_3 = 777;

    public static final int MINECRAFT_26_4 = 778;
    public static final int MINECRAFT_26_4_1 = 779;

    public static final int MINIMUM_SUPPORTED_VERSION = MINECRAFT_1_8;
    public static final int MAXIMUM_SUPPORTED_VERSION = MINECRAFT_26_4_1;

    @Getter
    @RequiredArgsConstructor
    public static class ProtocolMapping {
        public final int protocol;
        public final int packetId;
    }


    public static ProtocolMapping map(int protocol, int packetId) {
        return new ProtocolMapping(protocol, packetId);
    }
}
