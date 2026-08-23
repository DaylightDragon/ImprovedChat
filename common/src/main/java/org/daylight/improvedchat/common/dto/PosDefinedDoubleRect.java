package org.daylight.improvedchat.common.dto;

public record PosDefinedDoubleRect(double x1, double y1, double x2, double y2) {
    public PosDefinedDoubleRect(SizeDefinedIntRect rect) {
        this(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height());
    }
}
