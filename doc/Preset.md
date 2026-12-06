## Preset files

Unlike the config, there's no GUI for this, so you'll need to modify files to customize this.

You can find all your presets in `<minecraft dir>/config/robloxsafechat/presets`. By default there's five: Roblox, Modern Roblox, Hypixel, Rec Room, and SSBU. These defaults will be regenerated if the presets folder is deleted.

Each XML file in the folder is a preset you can select in the config menu.  
<img src="../doc_assets/presets.png" width="250"><p>

## Making new presets

So you want to make your own preset? Thankfully it's quite simple to.

Make sure the root tag of the XML is `<mcsafechat></mcsafechat>`.

A chat is defined like this:
```xml
<Chat text="this is a chat"/>
```
and a group is defined like this:
```xml
<Group name="this is a group">
  <!--put stuff inside this-->
</Group>
```

What if we put some more together?
```xml
<mcsafechat>
  <Chat text="This is in the root group"/>
  <Group name="Here's a group">
    <Chat text="...with a chat inside it!"/>
  </Group>
  <Group name="Group and soup">
    <Chat text="Do you like soup?"/>
    <Group name="Group inside a group">
      <Chat text="This chat is inside a group that's in a group that's in the root group."/>
      <Chat text="This one too."/>
    </Group>
  </Group>
</mcsafechat>
```
<img src="../doc_assets/preset_example.png" width="250"><p>

Simple enough right?
And now that you know how to make presets, you can customize it however you want, medium, rare, or well done.