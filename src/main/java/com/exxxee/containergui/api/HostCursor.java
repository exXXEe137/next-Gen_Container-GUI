package com.exxxee.containergui.api;

import net.minecraft.world.entity.player.Player;

/**
 * {@link net.minecraft.world.inventory.AbstractContainerMenu} 上的 duck 接口：
 * 菜单记住"当前宿主玩家"，这样光标（carried stack）变化能转发到玩家自己的 containerMenu。
 * <p>
 * 必须放在 mixin 包外：Mixin 会独占 {@code com.exxxee.containergui.mixin} 包，
 * 包内的非 @Mixin 类不允许被普通类加载器引用。
 */
public interface HostCursor {
    void bindHostPlayer(Player player);
}
