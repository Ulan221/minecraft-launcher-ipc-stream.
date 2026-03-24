package ru.minecraft.launcher.ipc.message.impl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.minecraft.launcher.ipc.message.Message;

/**
 * A message representing a new launcher update notification.
 *
 * <p>This message is used to convey information about a new launcher update, containing an {@link #updateId}
 * that uniquely identifies the update.</p>
 *
 * <p>It extends the {@link Message} class, providing the specific message type
 * {@code "NewLauncherUpdateMessage"} and an additional field for the update ID.</p>
 *
 * @see Message
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewLauncherUpdateMessage implements Message {

    /**
     * The unique identifier for the update.
     */
    private String updateId;
}
