## Inventory Item Groups

Inventory Item Groups brings Bedrock Edition's expandable item groups to the Creative inventory in Java Edition.

You can also create your own groups, including groups for items from other mods.

![preview](https://cdn.modrinth.com/data/cached_images/d7d786a50f7edea9e78131546ed9f94fd3c492fc.png)

## Usage

Click **+** to expand a group and **−** to collapse it.

You can customize the default groups or remove them entirely and create your own. Items within each group can follow their default order or be sorted alphabetically.

### Creating custom groups

1. Right-click **Item groups** in the mod settings and select **Add element**.
2. Expand the group and fill in **Group Name**. The name stays visible when you collapse the group.
3. Right-click **Tab IDs** and select **Add element**. Search for a Creative tab by name or ID, or enter its ID manually. Add a separate entry for each tab you want to use.
4. Choose which items to group using the lists below. To add a rule, right-click the list and select **Add element**.

Each tab groups only the items it already contains. The group appears in a tab when at least three items match.

| Setting | What to enter |
| --- | --- |
| **Include Items** | Enter an item tag or part of an item ID. Items that match any entry qualify. |
| **Exclude Items** | Use tags or partial IDs to filter out items matched by **Include Items**. |
| **Equivalent Item Ids** | Search by name or ID to pick individual items. These items stay in the group even if an exclusion matches them. |

For example, to group swords and axes in **Combat**, add `#minecraft:swords` and `_axe` as separate entries under **Include Items**. Add `wooden_` under **Exclude Items** to leave wooden weapons out.

You can preview items from the main menu. To see tab icons, open the settings while in a world. Press `F3 + H` to see item IDs in tooltips.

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
