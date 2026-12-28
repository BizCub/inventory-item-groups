## Inventory Item Groups

Inventory Item Groups brings Bedrock Edition's expandable item groups to the Creative inventory in Java Edition.

You can also create your own groups, including groups for items from other mods.

![preview](https://cdn.modrinth.com/data/cached_images/d7d786a50f7edea9e78131546ed9f94fd3c492fc.png)

## Usage

Click **+** to expand a group and **−** to collapse it.

You can customize the default groups or remove them entirely and create your own. Items within each group can follow their default order or be sorted alphabetically.

### Creating custom groups

1. Open the mod settings and right-click **Item groups**.
2. Select **Add element** to create a new group.
3. Enter a name in **Group Name**.
4. Find the Creative tab you want under **Id of menu tabs** and copy its ID into **Tab Id**.
5. Right-click **Contained Item Ids** and select **Add element**.
6. Enter a full item ID or part of an ID to match multiple items.

Press `F3 + H` to see item IDs in tooltips.

To remove a group or an item ID, right-click its entry and select **Remove**. You can also drag entries to reorder them.

For example, here's a custom group in Cobblemon's blocks tab.

![preview](https://cdn.modrinth.com/data/adriDDJt/images/35346a90b21b58b112a6e7b8c13a483bba99a85e.png)

<details>
<summary>Configuration Settings</summary>

![preview](https://cdn.modrinth.com/data/adriDDJt/images/735c8e9a4a88e66caa178d3139ea617c9485fd23.png)

</details>

### Translating group names

To translate a custom group name, [create a resource pack](https://minecraft.wiki/w/Tutorial:Creating_a_resource_pack) and add a translation for your group. Use the example below, replacing the group ID and name with your own.

<details>
<summary>Translation example</summary>

![preview](https://cdn.modrinth.com/data/cached_images/3c412e345ffaa5de06f0f2448fc65bc37a738825.png)

File path: assets\minecraft\lang\en_us.json

```json
{
  "group_name.inventory_item_groups.random_items": "Randoms"
}
```

</details>

## Dependencies

<!-- BEGIN: scl-optional -->

[Simple Config Lib](https://modrinth.com/mod/simple-config-lib) is required for the in-game configuration screen and for creating and reading configuration files.

Without it, the mod uses default settings and ignores existing configuration files.

<!-- END: scl-optional -->

On Fabric, [Fabric API](https://modrinth.com/mod/fabric-api) is required to display translated group names.

<!-- BEGIN: support -->

## Support

If you enjoy my projects, consider supporting their development!

[![Support me on Ko-fi](https://i.postimg.cc/SQ5ZLKg5/support-me-on-kofi-beige.png)](https://ko-fi.com/X8X71FI3YO)

<!-- END: support -->
