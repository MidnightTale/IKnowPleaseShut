package fun.mntale.iknowpleaseshut.mixin;

import fun.mntale.iknowpleaseshut.util.FilterUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.message.Message;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Logger.class, remap = false, priority = 2000)
public abstract class MixinLoggerFilter {

    @Shadow
    public abstract String getName();

    // Primary injection point - catches most internal logging
    @Inject(
        method = "logMessage(Ljava/lang/String;Lorg/apache/logging/log4j/Level;Lorg/apache/logging/log4j/Marker;Lorg/apache/logging/log4j/message/Message;Ljava/lang/Throwable;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void iknowpleaseshut$filterLogMessage(
        String fqcn,
        Level level,
        Marker marker,
        Message message,
        Throwable throwable,
        CallbackInfo ci
    ) {
        if (message != null) {
            String formattedMessage = message.getFormattedMessage();
            String loggerName = this.getName();

            if (
                FilterUtils.shouldSuppressMessage(loggerName, formattedMessage)
            ) {
                FilterUtils.recordMixinSuppression(formattedMessage);
                ci.cancel();
            }
        }
    }

    // Catch log(Level, Marker, String, Throwable) - string message variant
    @Inject(
        method = "log(Lorg/apache/logging/log4j/Level;Lorg/apache/logging/log4j/Marker;Ljava/lang/String;Ljava/lang/Throwable;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0
    )
    private void iknowpleaseshut$filterLogString(
        Level level,
        Marker marker,
        String message,
        Throwable throwable,
        CallbackInfo ci
    ) {
        String loggerName = this.getName();
        if (FilterUtils.shouldSuppressMessage(loggerName, message)) {
            FilterUtils.recordMixinSuppression(message);
            ci.cancel();
        }
    }

    // Catch log(Level, Marker, Message, Throwable) - Message object variant
    @Inject(
        method = "log(Lorg/apache/logging/log4j/Level;Lorg/apache/logging/log4j/Marker;Lorg/apache/logging/log4j/message/Message;Ljava/lang/Throwable;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0
    )
    private void iknowpleaseshut$filterLogMessageObject(
        Level level,
        Marker marker,
        Message message,
        Throwable throwable,
        CallbackInfo ci
    ) {
        if (message != null) {
            String formattedMessage = message.getFormattedMessage();
            String loggerName = this.getName();
            if (
                FilterUtils.shouldSuppressMessage(loggerName, formattedMessage)
            ) {
                FilterUtils.recordMixinSuppression(formattedMessage);
                ci.cancel();
            }
        }
    }

    // Catch warn(String) - direct warn calls
    @Inject(
        method = "warn(Ljava/lang/String;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0
    )
    private void iknowpleaseshut$filterWarnString(
        String message,
        CallbackInfo ci
    ) {
        String loggerName = this.getName();
        if (FilterUtils.shouldSuppressMessage(loggerName, message)) {
            FilterUtils.recordMixinSuppression(message);
            ci.cancel();
        }
    }

    // Catch warn(Marker, String) - warn with marker
    @Inject(
        method = "warn(Lorg/apache/logging/log4j/Marker;Ljava/lang/String;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0
    )
    private void iknowpleaseshut$filterWarnMarkerString(
        Marker marker,
        String message,
        CallbackInfo ci
    ) {
        String loggerName = this.getName();
        if (FilterUtils.shouldSuppressMessage(loggerName, message)) {
            FilterUtils.recordMixinSuppression(message);
            ci.cancel();
        }
    }
}
