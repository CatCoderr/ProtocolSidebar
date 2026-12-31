package me.catcoder.sidebar.text;

import lombok.NonNull;
import lombok.Value;

/**
 * Single frame of a component animation.
 *
 * @param <R> component entity type, same as the type of the sidebar
 */
@Value(staticConstructor = "of")
public class ComponentFrame<R> {

    @NonNull
    R component;
    /**
     * How many {@link ComponentIterator#next()} calls the frame lasts, i.e. ticks for a sidebar title.
     */
    long delay;
}
