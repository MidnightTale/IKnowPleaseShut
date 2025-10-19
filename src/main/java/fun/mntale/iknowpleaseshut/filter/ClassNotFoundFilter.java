package fun.mntale.iknowpleaseshut.filter;

import fun.mntale.iknowpleaseshut.util.FilterUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.config.Node;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.message.Message;

@Plugin(
    name = "ClassNotFoundFilter",
    category = Node.CATEGORY,
    elementType = Filter.ELEMENT_TYPE,
    printObject = true
)
public class ClassNotFoundFilter extends AbstractFilter {

    public ClassNotFoundFilter() {
        super(Result.NEUTRAL, Result.NEUTRAL);
    }

    @Override
    public Result filter(LogEvent event) {
        if (event == null) {
            return Result.NEUTRAL;
        }

        String loggerName = event.getLoggerName();
        Message message = event.getMessage();

        if (message == null) {
            return Result.NEUTRAL;
        }

        String formattedMessage = message.getFormattedMessage();

        if (FilterUtils.shouldSuppressMessage(loggerName, formattedMessage)) {
            FilterUtils.recordFilterSuppression(formattedMessage);
            return Result.DENY;
        }

        return Result.NEUTRAL;
    }

    @Override
    public Result filter(
        Logger logger,
        Level level,
        Marker marker,
        String msg,
        Object... params
    ) {
        return filter(logger.getName(), msg);
    }

    @Override
    public Result filter(
        Logger logger,
        Level level,
        Marker marker,
        Object msg,
        Throwable t
    ) {
        return filter(logger.getName(), msg != null ? msg.toString() : null);
    }

    @Override
    public Result filter(
        Logger logger,
        Level level,
        Marker marker,
        Message msg,
        Throwable t
    ) {
        return filter(
            logger.getName(),
            msg != null ? msg.getFormattedMessage() : null
        );
    }

    private Result filter(String loggerName, String message) {
        if (FilterUtils.shouldSuppressMessage(loggerName, message)) {
            FilterUtils.recordFilterSuppression(message);
            return Result.DENY;
        }

        return Result.NEUTRAL;
    }

    @PluginFactory
    public static ClassNotFoundFilter createFilter() {
        return new ClassNotFoundFilter();
    }
}
