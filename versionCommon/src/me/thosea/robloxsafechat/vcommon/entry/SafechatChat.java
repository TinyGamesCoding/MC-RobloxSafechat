package me.thosea.robloxsafechat.vcommon.entry;

import me.thosea.robloxsafechat.vcommon.entry.SafechatChat.SafechatChatImpl;

public sealed interface SafechatChat extends SafechatEntry permits SafechatChatImpl {
	static SafechatChat of(String text) {
		return new SafechatChatImpl(text);
	}
	record SafechatChatImpl(String text) implements SafechatChat {}
}