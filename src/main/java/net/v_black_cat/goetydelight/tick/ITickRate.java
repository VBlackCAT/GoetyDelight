package net.v_black_cat.goetydelight.tick;

/**
 * 每个实体独立的 tick 速率。
 * <p>
 * 默认 1.0 = 每秒 20 次；1.5 = 平均每秒 30 次；0.5 = 平均每秒 10 次。
 * 由 {@code TickRateManager} 驱动：每个 game tick 给实体累加这份速率，
 * 攒够一次就执行一次真正的 {@code Entity#tick()}（不足一次则这一 tick 不执行），
 * 不是改移动速度/攻速之类的替代方案。
 */
public interface ITickRate {
    float goetydelight$getTickRate();

    void goetydelight$setTickRate(float rate);

    long goetydelight$getRateExpiry();

    void goetydelight$setRateExpiry(long expiry);

    float goetydelight$getTickBudget();

    void goetydelight$setTickBudget(float budget);
}
