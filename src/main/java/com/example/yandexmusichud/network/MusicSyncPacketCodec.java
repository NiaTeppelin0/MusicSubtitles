package com.example.yandexmusichud.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MusicSyncPacketCodec {
    public static final String CHANNEL_ID = "yandexmusichud:sync";
    public static final byte MAGIC_1 = 0x4D;
    public static final byte MAGIC_2 = 0x53;
    public static final byte PROTOCOL_VERSION = 2;
    public static final int MAX_STRING_BYTES = 2048;
    public static final int MAX_LIST_ITEMS = 2048;
    public static final int MAX_PACKET_BYTES = 16384;

    public static final byte C2S_HELLO = 0x01;
    public static final byte C2S_CLOCK_PING = 0x02;
    public static final byte C2S_CREATE_ROOM = 0x03;
    public static final byte C2S_JOIN_ROOM = 0x04;
    public static final byte C2S_LEAVE_ROOM = 0x05;
    public static final byte C2S_UPDATE_TRACK = 0x06;
    public static final byte C2S_REQUEST_RESYNC = 0x07;
    public static final byte C2S_REPORT_STATS = 0x08;
    public static final byte C2S_KICK_PLAYER = 0x09;
    public static final byte C2S_BAN_PLAYER = 0x0A;
    public static final byte C2S_TRANSFER_HOST = 0x0B;
    public static final byte C2S_LIST_ROOMS = 0x0C;
    public static final byte C2S_SET_PROXIMITY = 0x0D;

    public static final byte S2C_HELLO_ACK = (byte) 0x81;
    public static final byte S2C_CLOCK_PONG = (byte) 0x82;
    public static final byte S2C_MOD_USERS = (byte) 0x83;
    public static final byte S2C_ROOM_STATE = (byte) 0x84;
    public static final byte S2C_SYNC_TRACK = (byte) 0x85;
    public static final byte S2C_ROOM_MEMBERS = (byte) 0x86;
    public static final byte S2C_SERVER_ROOMS = (byte) 0x87;
    public static final byte S2C_PROXIMITY_UPDATE = (byte) 0x88;
    public static final byte S2C_ERROR_NOTICE = (byte) 0x89;

    public static final byte ROOM_MODE_CREATED = 1;
    public static final byte ROOM_MODE_JOINED = 2;
    public static final byte ROOM_MODE_CLOSED = 3;
    public static final byte ROOM_MODE_KICKED = 4;
    public static final byte ROOM_MODE_HOST_RECONNECTING = 5;
    public static final byte ROOM_MODE_HOST_RESUMED = 6;
    public static final byte ROOM_MODE_HOST_TRANSFERRED = 7;

    public static final byte SOURCE_ROOM = 0;
    public static final byte SOURCE_PROXIMITY = 1;
    public static final byte SOURCE_RADIO = 2;

    public record SyncedTrackData(
            String artist,
            String title,
            String album,
            long positionMs,
            long durationMs,
            String status,
            String directUrl,
            String coverUrl,
            float playbackSpeed,
            long anchorServerTimeMs,
            long seq,
            String eventKind,
            int lyricsOffsetMs
    ) {}

    public record RoomMemberEntry(String name, String uuid, boolean isHost, int pingMs, int driftMs) {}
    public record PublicRoomEntry(String code, String hostName, int membersCount, boolean hasPassword, boolean isRadio, String trackTitle, String trackArtist) {}

    public sealed interface S2CPacket permits HelloAck, ClockPong, ModUsers, RoomState, SyncTrack, RoomMembers, ServerRooms, ProximityUpdate, ErrorNotice {}
    public record HelloAck(byte protocolVersion, long serverTimeMs, boolean proximityEnabled, float proximityRadius, boolean radioAllowed) implements S2CPacket {}
    public record ClockPong(long clientTimeMs, long serverRecvMs, long serverSendMs, int seq) implements S2CPacket {}
    public record ModUsers(List<UUID> uuids) implements S2CPacket {}
    public record RoomState(byte mode, String roomCode, String hostUuid, String hostName, boolean hasPassword, boolean isRadio, long extraMs, String reason) implements S2CPacket {}
    public record SyncTrack(String roomCode, byte sourceType, float proximityVolume, String hostName, SyncedTrackData track, long serverTimeMs) implements S2CPacket {}
    public record RoomMembers(String roomCode, List<RoomMemberEntry> members) implements S2CPacket {}
    public record ServerRooms(List<PublicRoomEntry> rooms) implements S2CPacket {}
    public record ProximityUpdate(boolean active, String hostUuid, String hostName, float distanceBlocks, float volumeMultiplier) implements S2CPacket {}
    public record ErrorNotice(String message) implements S2CPacket {}

    public sealed interface C2SPacket permits Hello, ClockPing, CreateRoom, JoinRoom, LeaveRoom, UpdateTrack, RequestResync, ReportStats, KickPlayer, BanPlayer, TransferHost, ListRooms, SetProximity {}
    public record Hello(String modVersion) implements C2SPacket {}
    public record ClockPing(long clientTimeMs, int seq) implements C2SPacket {}
    public record CreateRoom(String password, boolean isRadio) implements C2SPacket {}
    public record JoinRoom(String roomCode, String password) implements C2SPacket {}
    public record LeaveRoom() implements C2SPacket {}
    public record UpdateTrack(SyncedTrackData track) implements C2SPacket {}
    public record RequestResync() implements C2SPacket {}
    public record ReportStats(int pingMs, int driftMs) implements C2SPacket {}
    public record KickPlayer(String targetUuidOrName) implements C2SPacket {}
    public record BanPlayer(String targetUuidOrName) implements C2SPacket {}
    public record TransferHost(String targetUuidOrName) implements C2SPacket {}
    public record ListRooms() implements C2SPacket {}
    public record SetProximity(boolean broadcastEnabled, boolean listenEnabled) implements C2SPacket {}

    private MusicSyncPacketCodec() {}

    public static byte[] encodeHello(String modVersion) {
        return encode(C2S_HELLO, out -> writeString(out, modVersion));
    }

    public static byte[] encodeClockPing(long clientTimeMs, int seq) {
        return encode(C2S_CLOCK_PING, out -> {
            out.writeLong(clientTimeMs);
            out.writeInt(seq);
        });
    }

    public static byte[] encodeCreateRoom(String password, boolean isRadio) {
        return encode(C2S_CREATE_ROOM, out -> {
            writeString(out, password);
            out.writeBoolean(isRadio);
        });
    }

    public static byte[] encodeJoinRoom(String roomCode, String password) {
        return encode(C2S_JOIN_ROOM, out -> {
            writeString(out, roomCode);
            writeString(out, password);
        });
    }

    public static byte[] encodeLeaveRoom() {
        return encode(C2S_LEAVE_ROOM, out -> {});
    }

    public static byte[] encodeUpdateTrack(SyncedTrackData track) {
        return encode(C2S_UPDATE_TRACK, out -> writeTrack(out, track));
    }

    public static byte[] encodeRequestResync() {
        return encode(C2S_REQUEST_RESYNC, out -> {});
    }

    public static byte[] encodeReportStats(int pingMs, int driftMs) {
        return encode(C2S_REPORT_STATS, out -> {
            out.writeInt(pingMs);
            out.writeInt(driftMs);
        });
    }

    public static byte[] encodeKickPlayer(String target) {
        return encode(C2S_KICK_PLAYER, out -> writeString(out, target));
    }

    public static byte[] encodeBanPlayer(String target) {
        return encode(C2S_BAN_PLAYER, out -> writeString(out, target));
    }

    public static byte[] encodeTransferHost(String target) {
        return encode(C2S_TRANSFER_HOST, out -> writeString(out, target));
    }

    public static byte[] encodeListRooms() {
        return encode(C2S_LIST_ROOMS, out -> {});
    }

    public static byte[] encodeSetProximity(boolean broadcastEnabled, boolean listenEnabled) {
        return encode(C2S_SET_PROXIMITY, out -> {
            out.writeBoolean(broadcastEnabled);
            out.writeBoolean(listenEnabled);
        });
    }

    public static byte[] encodeHelloAck(byte protocolVersion, long serverTimeMs, boolean proximityEnabled, float proximityRadius, boolean radioAllowed) {
        return encode(S2C_HELLO_ACK, out -> {
            out.writeByte(protocolVersion);
            out.writeLong(serverTimeMs);
            out.writeBoolean(proximityEnabled);
            out.writeFloat(proximityRadius);
            out.writeBoolean(radioAllowed);
        });
    }

    public static byte[] encodeClockPong(long clientTimeMs, long serverRecvMs, long serverSendMs, int seq) {
        return encode(S2C_CLOCK_PONG, out -> {
            out.writeLong(clientTimeMs);
            out.writeLong(serverRecvMs);
            out.writeLong(serverSendMs);
            out.writeInt(seq);
        });
    }

    public static byte[] encodeSyncTrack(String roomCode, byte sourceType, float proximityVolume, String hostName, SyncedTrackData track, long serverTimeMs) {
        return encode(S2C_SYNC_TRACK, out -> {
            writeString(out, roomCode);
            out.writeByte(sourceType);
            out.writeFloat(proximityVolume);
            writeString(out, hostName);
            writeTrack(out, track);
            out.writeLong(serverTimeMs);
        });
    }

    public static C2SPacket decodeC2S(byte[] data) throws IOException {
        if (data == null || data.length < 4 || data.length > MAX_PACKET_BYTES) {
            throw new IOException("Invalid C2S packet length");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            byte m1 = in.readByte();
            byte m2 = in.readByte();
            byte ver = in.readByte();
            byte type = in.readByte();
            if (m1 != MAGIC_1 || m2 != MAGIC_2 || ver != PROTOCOL_VERSION) {
                throw new IOException("Invalid packet header");
            }
            return switch (type) {
                case C2S_HELLO -> new Hello(readString(in));
                case C2S_CLOCK_PING -> new ClockPing(in.readLong(), in.readInt());
                case C2S_CREATE_ROOM -> new CreateRoom(readString(in), in.readBoolean());
                case C2S_JOIN_ROOM -> new JoinRoom(readString(in), readString(in));
                case C2S_LEAVE_ROOM -> new LeaveRoom();
                case C2S_UPDATE_TRACK -> new UpdateTrack(readTrack(in));
                case C2S_REQUEST_RESYNC -> new RequestResync();
                case C2S_REPORT_STATS -> new ReportStats(in.readInt(), in.readInt());
                case C2S_KICK_PLAYER -> new KickPlayer(readString(in));
                case C2S_BAN_PLAYER -> new BanPlayer(readString(in));
                case C2S_TRANSFER_HOST -> new TransferHost(readString(in));
                case C2S_LIST_ROOMS -> new ListRooms();
                case C2S_SET_PROXIMITY -> new SetProximity(in.readBoolean(), in.readBoolean());
                default -> throw new IOException("Unknown C2S packet type: " + type);
            };
        }
    }

    public static S2CPacket decodeS2C(byte[] data) throws IOException {
        if (data == null || data.length < 4 || data.length > MAX_PACKET_BYTES) {
            throw new IOException("Invalid S2C packet length");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            byte m1 = in.readByte();
            byte m2 = in.readByte();
            byte ver = in.readByte();
            byte type = in.readByte();
            if (m1 != MAGIC_1 || m2 != MAGIC_2 || ver != PROTOCOL_VERSION) {
                throw new IOException("Invalid packet header");
            }
            return switch (type) {
                case S2C_HELLO_ACK -> new HelloAck(in.readByte(), in.readLong(), in.readBoolean(), in.readFloat(), in.readBoolean());
                case S2C_CLOCK_PONG -> new ClockPong(in.readLong(), in.readLong(), in.readLong(), in.readInt());
                case S2C_MOD_USERS -> {
                    int count = Math.min(MAX_LIST_ITEMS, in.readUnsignedShort());
                    List<UUID> uuids = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        uuids.add(new UUID(in.readLong(), in.readLong()));
                    }
                    yield new ModUsers(uuids);
                }
                case S2C_ROOM_STATE -> new RoomState(
                        in.readByte(),
                        readString(in),
                        readString(in),
                        readString(in),
                        in.readBoolean(),
                        in.readBoolean(),
                        in.readLong(),
                        readString(in)
                );
                case S2C_SYNC_TRACK -> new SyncTrack(
                        readString(in),
                        in.readByte(),
                        in.readFloat(),
                        readString(in),
                        readTrack(in),
                        in.readLong()
                );
                case S2C_ROOM_MEMBERS -> {
                    String roomCode = readString(in);
                    int count = Math.min(MAX_LIST_ITEMS, in.readUnsignedShort());
                    List<RoomMemberEntry> entries = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        entries.add(new RoomMemberEntry(
                                readString(in),
                                readString(in),
                                in.readBoolean(),
                                in.readInt(),
                                in.readInt()
                        ));
                    }
                    yield new RoomMembers(roomCode, entries);
                }
                case S2C_SERVER_ROOMS -> {
                    int count = Math.min(MAX_LIST_ITEMS, in.readUnsignedShort());
                    List<PublicRoomEntry> rooms = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        rooms.add(new PublicRoomEntry(
                                readString(in),
                                readString(in),
                                in.readUnsignedShort(),
                                in.readBoolean(),
                                in.readBoolean(),
                                readString(in),
                                readString(in)
                        ));
                    }
                    yield new ServerRooms(rooms);
                }
                case S2C_PROXIMITY_UPDATE -> new ProximityUpdate(
                        in.readBoolean(),
                        readString(in),
                        readString(in),
                        in.readFloat(),
                        in.readFloat()
                );
                case S2C_ERROR_NOTICE -> new ErrorNotice(readString(in));
                default -> throw new IOException("Unknown S2C packet type: " + type);
            };
        }
    }

    @FunctionalInterface
    private interface BodyWriter {
        void write(DataOutputStream out) throws IOException;
    }

    private static byte[] encode(byte type, BodyWriter writer) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(128);
            DataOutputStream out = new DataOutputStream(baos);
            out.writeByte(MAGIC_1);
            out.writeByte(MAGIC_2);
            out.writeByte(PROTOCOL_VERSION);
            out.writeByte(type);
            writer.write(out);
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to encode MusicSync packet", e);
        }
    }

    private static void writeTrack(DataOutputStream out, SyncedTrackData t) throws IOException {
        writeString(out, t.artist());
        writeString(out, t.title());
        writeString(out, t.album());
        out.writeLong(t.positionMs());
        out.writeLong(t.durationMs());
        writeString(out, t.status());
        writeString(out, t.directUrl());
        writeString(out, t.coverUrl());
        out.writeFloat(t.playbackSpeed());
        out.writeLong(t.anchorServerTimeMs());
        out.writeLong(t.seq());
        writeString(out, t.eventKind());
        out.writeInt(t.lyricsOffsetMs());
    }

    private static SyncedTrackData readTrack(DataInputStream in) throws IOException {
        return new SyncedTrackData(
                readString(in),
                readString(in),
                readString(in),
                in.readLong(),
                in.readLong(),
                readString(in),
                readString(in),
                readString(in),
                in.readFloat(),
                in.readLong(),
                in.readLong(),
                readString(in),
                in.readInt()
        );
    }

    private static void writeString(DataOutputStream out, String val) throws IOException {
        if (val == null || val.isEmpty()) {
            out.writeShort(0);
            return;
        }
        byte[] bytes = val.getBytes(StandardCharsets.UTF_8);
        int len = bytes.length;
        if (len > MAX_STRING_BYTES) {
            len = MAX_STRING_BYTES;
            if ((bytes[len] & 0xC0) == 0x80) {
                while (len > 0 && (bytes[len - 1] & 0xC0) == 0x80) {
                    len--;
                }
                if (len > 0) {
                    len--;
                }
            }
        }
        out.writeShort(len);
        if (len > 0) {
            out.write(bytes, 0, len);
        }
    }

    private static String readString(DataInputStream in) throws IOException {
        int len = in.readUnsignedShort();
        if (len > MAX_STRING_BYTES) {
            throw new IOException("String length exceeds maximum: " + len);
        }
        if (len == 0) {
            return "";
        }
        byte[] bytes = in.readNBytes(len);
        if (bytes.length != len) {
            throw new IOException("Truncated string payload");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
