package velrondevs.codechickenlib.inventory.container.data;

import velrondevs.codechickenlib.data.MCDataInput;
import velrondevs.codechickenlib.data.MCDataOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;

/**
 * Created by brandon3055 on 09/09/2023
 */
public class ShortData extends AbstractDataStore<Short> {

    public ShortData() {
        super((short) 0);
    }

    public ShortData(short defaultValue) {
        super(defaultValue);
    }

    @Override
    public void toBytes(MCDataOutput buf) {
        buf.writeShort(value);
    }

    @Override
    public void fromBytes(MCDataInput buf) {
        value = buf.readShort();
    }

    @Override
    public Tag toTag(HolderLookup.Provider holders) {
        return ShortTag.valueOf(value);
    }

    @Override
    public void fromTag(HolderLookup.Provider holders, Tag tag) {
        value = ((NumericTag) tag).shortValue();
    }
}
