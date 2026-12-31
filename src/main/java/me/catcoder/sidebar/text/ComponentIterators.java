package me.catcoder.sidebar.text;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

@UtilityClass
public class ComponentIterators {

    /**
     * Creates new animation which cycles through the given frames.
     *
     * @param frames - frames to show, must not be empty
     * @param <R>    - component entity type
     * @return new component animation
     */
    public static <R> ComponentIterator<R> ofFrames(@NonNull List<ComponentFrame<R>> frames) {
        Preconditions.checkArgument(!frames.isEmpty(), "Animation must have at least one frame");

        Iterator<ComponentFrame<R>> iterator = Iterators.cycle(ImmutableList.copyOf(frames));

        return new ComponentIterator<R>() {

            private ComponentFrame<R> currentFrame;
            private long remaining;

            @Override
            public R next() {
                if (currentFrame == null || --remaining <= 0) {
                    currentFrame = iterator.next();
                    remaining = currentFrame.getDelay();
                }

                return currentFrame.getComponent();
            }
        };
    }

    /**
     * Converts a text animation to a component animation,
     * e.g. {@code map(animation, MiniMessage.miniMessage()::deserialize)}.
     *
     * @param iterator - text animation
     * @param mapper   - function that turns the text into a component
     * @param <R>      - component entity type
     * @return new component animation
     */
    public static <R> ComponentIterator<R> map(@NonNull TextIterator iterator, @NonNull Function<? super String, ? extends R> mapper) {
        return new ComponentIterator<>() {
            @Override
            public R next() {
                return mapper.apply(iterator.next());
            }
        };
    }
}
