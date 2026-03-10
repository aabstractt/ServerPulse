package it.bitrule.serverpulse.strategy;

import lombok.Getter;

public final class WhitelistStrategy {

    @Getter private final static WhitelistStrategy instance = new WhitelistStrategy();

    public void execute(final boolean state) {

    }
}