package com.almarel.orion.brush.fawe.data;

import com.almarel.orion.brush.data.enums.OrionBrushType;
import org.bukkit.Material;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class EzEditsBrushState extends FaweBrushState {

    public EzEditsBrushState(Material tool, String label, String[] args) {
        super(tool, label, args);
    }

    @Override
    public OrionBrushType getBrushType() {
        return OrionBrushType.FAWE;
    }
}