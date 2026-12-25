package fr.frostbreker.onetwentyone.client.model;

/** Where the parts of a bat are at one moment: angles in degrees, distances in pixels. */
final class BatMotion {
    static final float DEGREE = (float) (Math.PI / 180.0D);
    /** One beat of the wings lasts half a second. */
    private static final float BEAT = 0.5F;
    /** Moment, value, moment, value... */
    private static final float[] HEAD = {0.0F, 0.0F, 0.125F, 20.0F, 0.5F, 0.0F};
    private static final float[] RISE = {0.0F, 0.0F, 0.125F, 2.0F, 0.25F, 1.0F, 0.375F, 0.0F, 0.4583F, -1.0F, 0.5F, 0.0F};
    private static final float[] BODY = {0.0F, 40.0F, 0.25F, 52.5F, 0.5F, 40.0F};
    private static final float[] FEET = {0.0F, 10.0F, 0.125F, -21.25F, 0.25F, -12.5F, 0.5F, 10.0F};
    private static final float[] WING = {0.0F, 85.0F, 0.125F, -55.0F, 0.25F, 50.0F, 0.375F, 70.0F, 0.5F, 85.0F};
    private static final float[] TIP = {0.0F, 10.5F, 0.0417F, 65.5F, 0.2083F, -135.0F, 0.5F, 10.5F};
    /** Head down, wrapped in the wings. */
    static final BatMotion RESTING = new BatMotion(180.0F, 0.5F, 180.0F, 0.0F, -10.0F, -120.0F, 1.0F);

    final float head;
    final float rise;
    final float body;
    final float feet;
    final float wing;
    final float tip;
    final float wingDepth;

    private BatMotion(float head, float rise, float body, float feet, float wing, float tip, float wingDepth) {
        this.head = head;
        this.rise = rise;
        this.body = body;
        this.feet = feet;
        this.wing = wing;
        this.tip = tip;
        this.wingDepth = wingDepth;
    }

    static BatMotion at(float ticks) {
        float time = ticks / 20.0F % BEAT;
        return new BatMotion(read(HEAD, time), read(RISE, time), read(BODY, time), read(FEET, time), read(WING, time), read(TIP, time), 0.0F);
    }

    private static float read(float[] line, float time) {
        for (int i = 2; i < line.length; i += 2) {
            if (time <= line[i]) {
                float part = (time - line[i - 2]) / (line[i] - line[i - 2]);
                return line[i - 1] + (line[i + 1] - line[i - 1]) * part;
            }
        }
        return line[line.length - 1];
    }
}
