package com.iamfaizankhalid.hysabkytab;

import java.io.Serializable;

/** Simple immutable two-value tuple used by dashboard/local query helpers. */
public final class ValuePair<A, B> implements Serializable {
    private final A first;
    private final B second;

    public ValuePair(A first, B second) {
        this.first = first;
        this.second = second;
    }

    public A getFirst() {
        return first;
    }

    public B getSecond() {
        return second;
    }

    @Override
    public boolean equals(Object equalsObject) {
        if (this == equalsObject) return true;
        if (!(equalsObject instanceof ValuePair)) return false;
        ValuePair<?, ?> other = (ValuePair<?, ?>) equalsObject;
        return (first == null ? other.first == null : first.equals(other.first))
                && (second == null ? other.second == null : second.equals(other.second));
    }

    @Override
    public int hashCode() {
        int hashValue = first != null ? first.hashCode() : 0;
        return hashValue * 31 + (second != null ? second.hashCode() : 0);
    }

    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }
}
