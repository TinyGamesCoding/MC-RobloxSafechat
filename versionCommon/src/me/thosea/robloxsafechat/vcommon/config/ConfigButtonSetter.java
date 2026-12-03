package me.thosea.robloxsafechat.vcommon.config;

public interface ConfigButtonSetter {
	void setText(String id, Object... params);
	default void setText(String id) {
		setText(id, new Object[0]);
	}

	void setTooltip(String id);
	void setTextTooltip(String textId, String tooltipId);
}