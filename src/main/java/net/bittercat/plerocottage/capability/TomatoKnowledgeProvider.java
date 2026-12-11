package net.bittercat.plerocottage.capability;

import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class TomatoKnowledgeProvider {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, PleroCottage.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TomatoKnowledge>> TOMATO_KNOWLEDGE =
        ATTACHMENT_TYPES.register(TomatoKnowledge.ID, () -> AttachmentType.builder(TomatoKnowledge::new)
            .serialize(new TomatoKnowledgeSerializer())
            .copyOnDeath()
            .build());

    private TomatoKnowledgeProvider() {
    }

    private static final class TomatoKnowledgeSerializer
        implements IAttachmentSerializer<CompoundTag, TomatoKnowledge> {
        @Override
        public TomatoKnowledge read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider registries) {
            TomatoKnowledge knowledge = new TomatoKnowledge();
            knowledge.load(tag);
            return knowledge;
        }

        @Override
        public CompoundTag write(TomatoKnowledge knowledge, HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            knowledge.save(tag);
            return tag;
        }
    }
}
