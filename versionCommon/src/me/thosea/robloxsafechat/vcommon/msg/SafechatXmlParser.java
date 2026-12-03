package me.thosea.robloxsafechat.vcommon.msg;

import me.thosea.robloxsafechat.vcommon.entry.SafechatChat;
import me.thosea.robloxsafechat.vcommon.entry.SafechatEntry;
import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// tag name mcsafechat
public final class SafechatXmlParser {
	private SafechatXmlParser() {}

	public static SafechatGroup parse(String name, Element document) {
		return SafechatGroup.of(name, parseChildren(document));
	}

	private static List<SafechatEntry> parseChildren(Element root) {
		List<SafechatEntry> result = new ArrayList<>();
		NodeList list = root.getChildNodes();
		for(int i = 0; i < list.getLength(); i++) {
			if(!((list.item(i)) instanceof Element element)) {
				continue;
			}
			String tag = element.getTagName();
			if("Chat".equals(tag)) {
				String text = element.getAttribute("text");
				Objects.requireNonNull(text, "Missing text in Chat element");
				result.add(SafechatChat.of(text));
			} else if("Group".equals(tag)) {
				String name = element.getAttribute("name");
				Objects.requireNonNull(name, "Missing name in Group element");
				result.add(SafechatGroup.of(name, parseChildren(element)));
			} else {
				throw new IllegalStateException("Unknown tag " + tag);
			}
		}
		return result;
	}
}