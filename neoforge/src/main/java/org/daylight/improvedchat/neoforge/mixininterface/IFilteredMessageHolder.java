package org.daylight.improvedchat.neoforge.mixininterface;

public interface IFilteredMessageHolder {
    boolean improvedChat$isExcludedByFilter();
    void improvedChat$setExcludedByFilter(boolean detectedByFilter);
    void improvedChat$refilter();
    void improvedChat$refilter(boolean forceRefilter);
}
