/*
 * This file is part of TabTPS, licensed under the MIT License.
 *
 * Copyright (c) 2020-2024 Jason Penilla
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package xyz.jpenilla.tabtps.paper;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class JoinQuitListener implements Listener {
  private final TabTPSPlugin plugin;

  public JoinQuitListener(final TabTPSPlugin plugin) {
    this.plugin = plugin;
  }

  @EventHandler
  public void onJoin(final PlayerJoinEvent e) {
    this.plugin.userService().handleJoin(e.getPlayer());
  }

  @EventHandler
  public void onQuit(final PlayerQuitEvent e) {
    this.plugin.userService().handleQuit(e.getPlayer());
  }

  /**
   * Registers a listener for Paper's PlayerClientLoadedWorldEvent, looked up by name
   * because it is newer than the Paper API this module compiles against.
   */
  @SuppressWarnings("unchecked")
  public void registerClientLoadedWorldListener() {
    final Class<? extends Event> eventClass;
    try {
      eventClass = (Class<? extends Event>) Class.forName("io.papermc.paper.event.player.PlayerClientLoadedWorldEvent");
    } catch (final ClassNotFoundException e) {
      return;
    }
    this.plugin.getServer().getPluginManager().registerEvent(eventClass, this, EventPriority.MONITOR, (listener, event) -> {
      if (eventClass.isInstance(event)) {
        this.onClientLoadedWorld(((PlayerEvent) event).getPlayer());
      }
    }, this.plugin);
  }

  // The client drops a boss bar it receives before it has finished loading the world (as happens on join),
  // so show it again once the client reports it has loaded.
  private void onClientLoadedWorld(final Player player) {
    final BukkitUser user = this.plugin.userService().userStorage().get(player.getUniqueId());
    if (user != null && user.bossBar().enabled()) {
      user.bossBar().startDisplay();
    }
  }
}
