package dev.tizu.hexcessible.accessor;

/** Maps Hex Casting's full-screen center and scale into an embedded screen viewport. */
public record DrawingViewport(float minX, float minY, float maxX, float maxY,
        float screenWidth, float screenHeight) {
    public DrawingViewport {
        if (maxX <= minX || maxY <= minY)
            throw new IllegalArgumentException("Drawing viewport must have positive area");
        if (screenWidth <= 0 || screenHeight <= 0)
            throw new IllegalArgumentException("Screen dimensions must be positive");
    }

    public float scale() {
        return (float) Math.sqrt(((maxX - minX) * (maxY - minY))
                / (screenWidth * screenHeight));
    }

    public float translateX(float screenX) {
        return screenX - screenWidth / 2f + (minX + maxX) / 2f;
    }

    public float translateY(float screenY) {
        return screenY - screenHeight / 2f + (minY + maxY) / 2f;
    }

    public float untranslateX(float viewportX) {
        return viewportX - (minX + maxX) / 2f + screenWidth / 2f;
    }

    public float untranslateY(float viewportY) {
        return viewportY - (minY + maxY) / 2f + screenHeight / 2f;
    }

    public boolean contains(float x, float y) {
        return x >= minX && x < maxX && y >= minY && y < maxY;
    }
}
