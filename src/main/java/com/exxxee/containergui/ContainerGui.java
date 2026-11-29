package com.exxxee.containergui;

import com.exxxee.containergui.Network.ServerNetWorking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 内核入口：只做库的事情——注册网络通道。
 * 窗口内容（注册类型、何时打开）全部交给使用方 mod 自己决定。
 */
public class ContainerGui implements ModInitializer {
	public static final String MOD_ID = "containergui";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ServerNetWorking.register();
	}
}
