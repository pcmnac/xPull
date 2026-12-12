package io.github.pcmnac.xpull.test;

import io.github.pcmnac.xpull.Result;
import io.github.pcmnac.xpull.Tag;
import io.github.pcmnac.xpull.XPull;
import java.util.List;

/** Models and readers for the two sample documents of the original demo app. */
public final class Samples {

  private Samples() {}

  public record Item(String title, String description) {}

  public record Server(String id, String username, String password) {}

  public record Mirror(String id, String name, String url, String mirrorOf) {}

  // declared once, reused for every document and thread
  private static final Tag<String> ITEM_TITLE = Tag.text("title");
  private static final Tag<String> ITEM_DESCRIPTION = Tag.text("description");

  public static final Tag<List<Item>> ITEMS =
      Tag.list(
          Tag.of(
              "channel/item",
              p -> {
                Result r = XPull.parse(p, ITEM_TITLE, ITEM_DESCRIPTION);
                return new Item(r.get(ITEM_TITLE), r.get(ITEM_DESCRIPTION));
              }));

  private static final Tag<String> ID = Tag.text("id");
  private static final Tag<String> USERNAME = Tag.text("username");
  private static final Tag<String> PASSWORD = Tag.text("password");

  public static final Tag<List<Server>> SERVERS =
      Tag.list(
          Tag.of(
              "servers/server",
              p -> {
                Result r = XPull.parse(p, ID, USERNAME, PASSWORD);
                return new Server(r.get(ID), r.get(USERNAME), r.get(PASSWORD));
              }));

  private static final Tag<String> MIRROR_ID = Tag.text("id").required();
  private static final Tag<String> MIRROR_NAME = Tag.text("name");
  private static final Tag<String> MIRROR_URL = Tag.text("url").required();
  private static final Tag<String> MIRROR_OF = Tag.text("mirrorOf").required();

  public static final Tag<List<Mirror>> MIRRORS =
      Tag.list(
          Tag.of(
              "mirrors/mirror",
              p -> {
                Result r = XPull.parse(p, MIRROR_ID, MIRROR_NAME, MIRROR_URL, MIRROR_OF);
                return new Mirror(
                    r.get(MIRROR_ID), r.get(MIRROR_NAME), r.get(MIRROR_URL), r.get(MIRROR_OF));
              }));
}
