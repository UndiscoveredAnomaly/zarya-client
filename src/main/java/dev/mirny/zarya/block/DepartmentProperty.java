package dev.mirny.zarya.block;

import dev.mirny.zarya.access.Department;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.block.state.properties.EnumProperty;

final class DepartmentProperty extends EnumProperty<Department> {
    DepartmentProperty(String name) {
        super(name, Department.class, List.of(Department.values()));
    }

    @Override
    public Optional<Department> getValue(String name) {
        return super.getValue(name).or(() -> Department.bySavedName(name));
    }
}
