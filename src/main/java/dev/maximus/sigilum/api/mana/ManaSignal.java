package dev.maximus.sigilum.api.mana;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ManaSignal {
    private final Map<ResourceLocation, Double> aspects = new HashMap<>();
    private double amount;
    private double pressure;
    private double frequency;
    private double instability;
    private Direction direction;
    private double speedPixelsPerTick = 1.0D;

    public ManaSignal(double amount) {
        this.amount = Math.max(0.0D, amount);
        this.pressure = 1.0D;
        this.frequency = 1.0D;
        this.instability = 0.0D;
        this.direction = Direction.NORTH;
    }

    public ManaSignal copy() {
        ManaSignal copy = new ManaSignal(this.amount);
        copy.pressure = this.pressure;
        copy.frequency = this.frequency;
        copy.instability = this.instability;
        copy.direction = this.direction;
        copy.speedPixelsPerTick = this.speedPixelsPerTick;
        copy.aspects.putAll(this.aspects);
        return copy;
    }

    public double amount() {
        return this.amount;
    }

    public void setAmount(double amount) {
        this.amount = Math.max(0.0D, amount);
    }

    public void multiplyAmount(double multiplier) {
        this.setAmount(this.amount * multiplier);
    }

    public double pressure() {
        return this.pressure;
    }

    public void setPressure(double pressure) {
        this.pressure = pressure;
    }

    public void multiplyPressure(double multiplier) {
        this.pressure *= multiplier;
    }

    public void invertPressure() {
        this.pressure *= -1.0D;
    }

    public double frequency() {
        return this.frequency;
    }

    public void setFrequency(double frequency) {
        this.frequency = Math.max(0.05D, frequency);
    }

    public void multiplyFrequency(double multiplier) {
        this.setFrequency(this.frequency * multiplier);
    }

    public double instability() {
        return this.instability;
    }

    public void addInstability(double amount) {
        this.instability = Math.max(0.0D, this.instability + amount);
    }

    public void multiplyInstability(double multiplier) {
        this.instability = Math.max(0.0D, this.instability * multiplier);
    }

    public Direction direction() {
        return this.direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public double aspect(ResourceLocation aspectId) {
        return this.aspects.getOrDefault(aspectId, 0.0D);
    }

    public void addAspect(ResourceLocation aspectId, double amount) {
        this.aspects.merge(aspectId, amount, Double::sum);
    }

    public Map<ResourceLocation, Double> aspects() {
        return Collections.unmodifiableMap(this.aspects);
    }

    public double speedPixelsPerTick() {
        return this.speedPixelsPerTick;
    }

    public void setSpeedPixelsPerTick(double speedPixelsPerTick) {
        this.speedPixelsPerTick = Math.max(0.1D, speedPixelsPerTick);
    }
}