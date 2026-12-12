package root.intelligentasteroidsshooter.ui;

/** A controller that must release resources (timers, threads) when its window closes, however it is closed. */
public interface ClosableView {
    void onClose();
}
