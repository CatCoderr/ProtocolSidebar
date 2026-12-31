package me.catcoder.sidebar.text;

import java.util.Iterator;

/**
 * Endless animation which produces components of the sidebar's own type, e.g. Adventure's Component.
 * Unlike {@link TextIterator}, frames are used as they are and never pass through legacy text,
 * so hex colors, gradients, fonts and so on are preserved.
 *
 * @param <R> component entity type, same as the type of the sidebar
 * @see ComponentIterators
 */
public abstract class ComponentIterator<R> implements Iterator<R> {

    @Override
    public abstract R next();

    @Override
    public boolean hasNext() {
        return true;
    }
}
