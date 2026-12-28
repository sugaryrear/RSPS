package io.xeros.net;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.util.AttributeKey;
import io.netty.util.NetUtil;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Optional, authenticated preface from the loopback browser gateway. */
public final class BrowserProxyIdentity extends ByteToMessageDecoder {
    public static final AttributeKey<String> IP = AttributeKey.valueOf("rsps.browser.ip");
    private static final Map<String, Long> seen = new HashMap<>();
    private static final String KEY = loadKey();

    private static String loadKey() {
        String env = System.getenv("RSPS_BROWSER_PROXY_KEY");
        if (env != null) return env;
        try { return Files.readString(Path.of(".gradle", "rsps-browser-proxy.key")).trim(); }
        catch (java.io.IOException missing) { return null; }
    }

    @Override protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        if (!in.isReadable()) return;
        if (in.getUnsignedByte(in.readerIndex()) != 249) {
            out.add(in.readRetainedSlice(in.readableBytes()));
            ctx.pipeline().remove(this);
            return;
        }
        InetSocketAddress peer = (InetSocketAddress) ctx.channel().remoteAddress();
        if (peer == null || !peer.getAddress().isLoopbackAddress() || KEY == null || !KEY.matches("[a-f0-9]{64}")) {
            ctx.close();
            return;
        }
        int end = in.indexOf(in.readerIndex() + 1, in.writerIndex(), (byte)'\n');
        if (end < 0) {
            if (in.readableBytes() > 180) ctx.close();
            return;
        }
        if (end - in.readerIndex() > 180) { ctx.close(); return; }
        in.readByte();
        String line = in.readCharSequence(end - in.readerIndex(), StandardCharsets.US_ASCII).toString();
        in.readByte();
        String[] parts = line.split(" ", -1);
        if (parts.length != 4 || !parts[0].matches("[0-9]{10}") || !parts[1].matches("[a-f0-9]{32}")
                || !(NetUtil.isValidIpV4Address(parts[2]) || NetUtil.isValidIpV6Address(parts[2]))
                || !parts[3].matches("[a-f0-9]{64}")) { ctx.close(); return; }
        long now = System.currentTimeMillis() / 1000;
        if (Math.abs(now - Long.parseLong(parts[0])) > 30) { ctx.close(); return; }
        byte[] key = hex(KEY);
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        byte[] expected = mac.doFinal((parts[0]+" "+parts[1]+" "+parts[2]).getBytes(StandardCharsets.US_ASCII));
        if (!MessageDigest.isEqual(expected, hex(parts[3]))) { ctx.close(); return; }
        synchronized (seen) {
            seen.entrySet().removeIf(e -> e.getValue() < now - 30);
            if (seen.size() >= 8192 || seen.putIfAbsent(parts[1], now) != null) { ctx.close(); return; }
        }
        ctx.channel().attr(IP).set(parts[2]);
        ctx.pipeline().remove(this); // Netty forwards any remaining bytes on removal.
    }

    private static byte[] hex(String text) {
        byte[] result = new byte[text.length() / 2];
        for (int i = 0; i < result.length; i++)
            result[i] = (byte) Integer.parseInt(text.substring(i * 2, i * 2 + 2), 16);
        return result;
    }
}
