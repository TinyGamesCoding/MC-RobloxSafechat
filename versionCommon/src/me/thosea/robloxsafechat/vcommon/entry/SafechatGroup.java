package me.thosea.robloxsafechat.vcommon.entry;

import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup.SafechatGroupImpl;

import java.util.Collections;
import java.util.List;

public sealed interface SafechatGroup extends SafechatEntry permits SafechatGroupImpl {
	List<SafechatEntry> entries();

	static SafechatGroup of(String text, List<SafechatEntry> entries) {
		return new SafechatGroupImpl(text, Collections.unmodifiableList(entries));
	}
	record SafechatGroupImpl(String text, List<SafechatEntry> entries) implements SafechatGroup {}

	SafechatGroup EMPTY = of("empty", List.of());
}