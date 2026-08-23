package org.daylight.improvedchat.common.dto;

public record SizeDefinedIntRect(int x, int y, int width, int height) {
    public SizeDefinedIntRect(PosDefinedDoubleRect rect) {
        this((int) rect.x1(), (int) rect.y1(), (int) (rect.x2() - rect.x1()), (int) (rect.y2() - rect.y1()));
    }
}
