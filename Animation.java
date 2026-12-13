public final class Animation {
    private final Sprite[] right;
    private final Sprite[] left;
    private final int[] sequence;
    private final double frameTime;
    private double timer;
    private int step;

    public Animation(Sprite[] frames, int[] sequence, double frameTime) {
        for (int index : sequence) {
            if (index < 0 || index >= frames.length)
                throw new IllegalArgumentException("Frame " + index + " does not exist");
        }
        this.right = frames;
        this.left = new Sprite[frames.length];
        for (int i = 0; i < frames.length; i++) left[i] = frames[i].flipped();
        this.sequence = sequence;
        this.frameTime = frameTime;
    }

    private Animation(Animation other) {
        this.right = other.right;
        this.left = other.left;
        this.sequence = other.sequence;
        this.frameTime = other.frameTime;
    }

    public static Animation load(String sheetPath, int frameWidth, int[] sequence, double frameTime) {
        return new Animation(Sprite.loadFrames(sheetPath, frameWidth), sequence, frameTime);
    }

    public static Animation single(Sprite sprite) {
        return new Animation(new Sprite[] { sprite }, new int[] { 0 }, 1.0);
    }

    public Animation copy() { return new Animation(this); }

    public void update(double dt) {
        timer += dt;
        while (timer >= frameTime) {
            timer -= frameTime;
            step = (step + 1) % sequence.length;
        }
    }

    public void reset() {
        timer = 0;
        step = 0;
    }

    public Sprite current(int facing) { return pick(sequence[step], facing); }

    public Sprite idle(int facing) { return pick(0, facing); }

    public Sprite pose(int frame, int facing) { return pick(Math.min(frame, right.length - 1), facing); }

    private Sprite pick(int frame, int facing) {
        return facing >= 0 ? right[frame] : left[frame];
    }

    public Animation scaled(int factor) {
        Sprite[] frames = new Sprite[right.length];
        for (int i = 0; i < right.length; i++) frames[i] = right[i].scaled(factor);
        return new Animation(frames, sequence, frameTime);
    }
}