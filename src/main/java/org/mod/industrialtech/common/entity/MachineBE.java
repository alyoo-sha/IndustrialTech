package org.mod.industrialtech.common.entity;

import org.mod.nova_core.nlib.inventory.BaseItemStackHandler;

/** Общий интерфейс машин: тик на сервере и доступ к слотам (для дропа при разрушении). */
public interface MachineBE {
    void serverTick();

    BaseItemStackHandler items();
}