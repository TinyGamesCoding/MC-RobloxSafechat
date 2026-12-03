package me.thosea.robloxsafechat.vcommon.entry;

public sealed interface SafechatEntry permits SafechatChat, SafechatGroup {
	String text();
}