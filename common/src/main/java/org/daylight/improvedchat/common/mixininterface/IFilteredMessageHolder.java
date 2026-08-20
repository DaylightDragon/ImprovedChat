package org.daylight.improvedchat.common.mixininterface;

public interface IFilteredMessageHolder {
    boolean improvedChat$isExcludedByFilter();
    void improvedChat$setExcludedByFilter(boolean detectedByFilter);
    void improvedChat$refilter();
    void improvedChat$refilter(boolean forceRefilter);
}
