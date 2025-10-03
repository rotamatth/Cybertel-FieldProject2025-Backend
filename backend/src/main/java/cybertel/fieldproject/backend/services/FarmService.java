package cybertel.fieldproject.backend.services;

import cybertel.fieldproject.backend.dto.FarmDto;
import cybertel.fieldproject.backend.entities.FarmEntity;

import java.util.List;

public interface FarmService {

    List<FarmDto> getFarmsForUser(String username);

    FarmDto createFarm(String username, FarmDto farmDto);

    FarmEntity getFarmForUser(Long farmId, String username);
}
