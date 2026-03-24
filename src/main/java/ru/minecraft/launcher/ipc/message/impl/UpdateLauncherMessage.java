package ru.minecraft.launcher.ipc.message.impl;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.minecraft.launcher.ipc.message.Message;

/**
 * A message representing a launcher update notification.
 *
 * <p>This message is used to convey information about a launcher update, containing a {@link #version}
 * that specifies the version of the update.</p>
 *
 * <p>It extends the {@link Message} class, providing the specific message type
 * {@code "UpdateLauncherMessage"} and an additional field for the version of the update.</p>
 *
 * @see Message
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateLauncherMessage implements Message {

    /**
     * The version of the launcher update.
     */
    private String version;
}
