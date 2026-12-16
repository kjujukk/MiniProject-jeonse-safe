package org.cloud.jeonse.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BuildingCacheDTO {

    private String pnu;

    private String source;

    private List<BuildingDTO> buildings;

    private List<BuildingUnitDTO> units;

}