public abstract class Matrix {
    public abstract void select(@org.jetbrains.annotations.NotNull String[] entries);
    protected int load(int[][][] parts) { return parts[0][0][0]; }
}
