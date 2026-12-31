package me.catcoder.sidebar;

import me.catcoder.sidebar.protocol.PacketIds;
import me.catcoder.sidebar.protocol.ProtocolConstants;
import me.catcoder.sidebar.util.version.MinecraftProtocolVersion;
import me.catcoder.sidebar.util.version.MinecraftVersion;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PacketIdsTest {


    @Test
    public void testPacketIds() {
        assertEquals(0x44, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_12_2));
        assertEquals(0x47, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_13));
        assertEquals(0x47, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_13_2));
        assertEquals(0x47, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_13_1));

        assertEquals(0x4B, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_14));
        assertEquals(0x4B, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_14_1));
        assertEquals(0x4B, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_14_2));
        assertEquals(0x4B, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_14_3));
        assertEquals(0x4B, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_14_4));


        assertEquals(0x56, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_19_3));
        assertEquals(0x5C, PacketIds.UPDATE_TEAMS.getPacketId(ProtocolConstants.MINECRAFT_1_20_2));
    }

    @Test
    public void testPacketIds26() {
        assertIds(ProtocolConstants.MINECRAFT_26_1, 0x4F, 0x62, 0x6A, 0x6D, 0x6E);
        assertIds(ProtocolConstants.MINECRAFT_26_2, 0x4F, 0x62, 0x6A, 0x6D, 0x6E);
        assertIds(ProtocolConstants.MINECRAFT_26_3, 0x50, 0x64, 0x6C, 0x6F, 0x70);
        assertIds(ProtocolConstants.MINECRAFT_26_4, 0x51, 0x65, 0x6D, 0x70, 0x71);
        assertIds(ProtocolConstants.MINECRAFT_26_4_1, 0x51, 0x65, 0x6D, 0x70, 0x71);
    }

    @Test
    public void testProtocolVersionLookup26() {
        assertEquals(777, MinecraftProtocolVersion.getVersion(new MinecraftVersion(26, 3, 0)));
        assertEquals(778, MinecraftProtocolVersion.getVersion(new MinecraftVersion(26, 4, 0)));
        assertEquals(779, MinecraftProtocolVersion.getVersion(new MinecraftVersion(26, 4, 1)));
    }

    private static void assertIds(int protocol, int resetScore, int display, int objective, int teams, int score) {
        assertEquals(resetScore, PacketIds.RESET_SCORE.getPacketId(protocol));
        assertEquals(display, PacketIds.OBJECTIVE_DISPLAY.getPacketId(protocol));
        assertEquals(objective, PacketIds.OBJECTIVE.getPacketId(protocol));
        assertEquals(teams, PacketIds.UPDATE_TEAMS.getPacketId(protocol));
        assertEquals(score, PacketIds.UPDATE_SCORE.getPacketId(protocol));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedVersion() {
        PacketIds.UPDATE_TEAMS.getPacketId(5); // 1.7.10, below the 1.8 floor this branch supports
    }
}
