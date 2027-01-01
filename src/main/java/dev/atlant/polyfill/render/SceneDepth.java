package dev.atlant.polyfill.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
//? if >=1.21.5
import com.mojang.blaze3d.opengl.GlTexture;
import dev.atlant.polyfill.PolyfillMod;
import dev.atlant.polyfill.compat.ShaderPackTraits;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;

import java.nio.ByteBuffer;

public final class SceneDepth {

    private static boolean disabled;
    private static int copyTexture;
    private static int copyFormat;
    private static int copyWidth;
    private static int copyHeight;
    private static int mainFramebuffer;
    private static int copyFramebuffer;

    private SceneDepth() {
    }

    public static int scaleForShader() {
        return disabled ? 1000 : Math.round(ShaderPackTraits.worldScale() * 1000.0f);
    }

    public static void expand() {
        if (disabled || !PolyfillMod.active()) {
            return;
        }
        float scale = ShaderPackTraits.worldScale();
        if (scale >= 1.0f) {
            return;
        }
        try {
            RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
            int texture = textureId(target);
            if (texture > 0 && target.width > 0 && target.height > 0) {
                expand(texture, target.width, target.height, scale);
            }
        } catch (Throwable error) {
            disabled = true;
            PolyfillMod.logger().error("Глубину уменьшенного мира растянуть не удалось — оставляем как есть", error);
        }
    }

    private static int textureId(RenderTarget target) {
        //? if >=1.21.5 {
        return target.getDepthTexture() instanceof GlTexture texture ? texture.glId() : 0;
        //?} else {
        /*return target.getDepthTextureId();
        *///?}
    }

    private static void expand(int texture, int width, int height, float scale) {
        int draw = GL11C.glGetInteger(GL30C.GL_DRAW_FRAMEBUFFER_BINDING);
        int read = GL11C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
        boolean scissor = GL11C.glIsEnabled(GL11C.GL_SCISSOR_TEST);
        try {
            if (scissor) {
                GL11C.glDisable(GL11C.GL_SCISSOR_TEST);
            }
            prepareCopy(texture, width, height);
            if (mainFramebuffer == 0) {
                mainFramebuffer = GL30C.glGenFramebuffers();
            }
            attach(mainFramebuffer, texture);
            int partWidth = Math.max(1, Math.round(width * scale));
            int partHeight = Math.max(1, Math.round(height * scale));
            blit(mainFramebuffer, copyFramebuffer, partWidth, partHeight, partWidth, partHeight);
            blit(copyFramebuffer, mainFramebuffer, partWidth, partHeight, width, height);
            attach(mainFramebuffer, 0);
        } finally {
            if (scissor) {
                GL11C.glEnable(GL11C.GL_SCISSOR_TEST);
            }
            GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, read);
            GL30C.glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, draw);
        }
    }

    private static void blit(int from, int to, int fromWidth, int fromHeight, int toWidth, int toHeight) {
        GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, from);
        GL30C.glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, to);
        GL30C.glBlitFramebuffer(0, 0, fromWidth, fromHeight, 0, 0, toWidth, toHeight,
                GL11C.GL_DEPTH_BUFFER_BIT, GL11C.GL_NEAREST);
    }

    private static void prepareCopy(int source, int width, int height) {
        int bound = GL11C.glGetInteger(GL11C.GL_TEXTURE_BINDING_2D);
        try {
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, source);
            int format = GL11C.glGetTexLevelParameteri(GL11C.GL_TEXTURE_2D, 0, GL11C.GL_TEXTURE_INTERNAL_FORMAT);
            if (copyTexture != 0 && format == copyFormat && width == copyWidth && height == copyHeight) {
                return;
            }
            if (copyTexture != 0) {
                GL11C.glDeleteTextures(copyTexture);
            }
            copyFormat = format;
            copyWidth = width;
            copyHeight = height;
            copyTexture = GL11C.glGenTextures();
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, copyTexture);
            GL11C.glTexParameteri(GL11C.GL_TEXTURE_2D, GL11C.GL_TEXTURE_MIN_FILTER, GL11C.GL_NEAREST);
            GL11C.glTexParameteri(GL11C.GL_TEXTURE_2D, GL11C.GL_TEXTURE_MAG_FILTER, GL11C.GL_NEAREST);
            boolean stencil = hasStencil(format);
            GL11C.glTexImage2D(GL11C.GL_TEXTURE_2D, 0, format, width, height, 0,
                    stencil ? GL30C.GL_DEPTH_STENCIL : GL11C.GL_DEPTH_COMPONENT,
                    !stencil ? GL11C.GL_FLOAT : format == GL30C.GL_DEPTH24_STENCIL8
                            ? GL30C.GL_UNSIGNED_INT_24_8 : GL30C.GL_FLOAT_32_UNSIGNED_INT_24_8_REV, (ByteBuffer) null);
        } finally {
            GL11C.glBindTexture(GL11C.GL_TEXTURE_2D, bound);
        }
        if (copyFramebuffer == 0) {
            copyFramebuffer = GL30C.glGenFramebuffers();
        }
        attach(copyFramebuffer, copyTexture);
        int status = GL30C.glCheckFramebufferStatus(GL30C.GL_FRAMEBUFFER);
        if (status != GL30C.GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("буфер копии глубины неполон: 0x" + Integer.toHexString(status));
        }
    }

    private static void attach(int framebuffer, int texture) {
        GL30C.glBindFramebuffer(GL30C.GL_FRAMEBUFFER, framebuffer);
        GL11C.glDrawBuffer(GL11C.GL_NONE);
        GL11C.glReadBuffer(GL11C.GL_NONE);
        GL30C.glFramebufferTexture2D(GL30C.GL_FRAMEBUFFER,
                hasStencil(copyFormat) ? GL30C.GL_DEPTH_STENCIL_ATTACHMENT : GL30C.GL_DEPTH_ATTACHMENT,
                GL11C.GL_TEXTURE_2D, texture, 0);
    }

    private static boolean hasStencil(int format) {
        return format == GL30C.GL_DEPTH24_STENCIL8 || format == GL30C.GL_DEPTH32F_STENCIL8;
    }
}
