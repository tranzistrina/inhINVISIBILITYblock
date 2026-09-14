package ru.inh.invisibilityblock.storage;

import ru.inh.invisibilityblock.model.VirtualBlock;

import java.util.Collection;

public interface VirtualBlockStorage {
    Collection<VirtualBlock> load();
    void save(Collection<VirtualBlock> blocks);
}
