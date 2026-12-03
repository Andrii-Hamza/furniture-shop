package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.repository.ColorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DefaultColorService implements ColorService {

    private final ColorRepository colorRepository;

    /**
     * No "exists?" query before the insert: the unique index on lower(name) is the only reliable check
     * (two parallel requests could both pass a pre-check). A duplicate ends with DataIntegrityViolationException.
     */
    @Override
    @Transactional
    public Color createColor(String name, String hex) {
        return this.colorRepository.save(new Color(null, name.strip(), hex));
    }
}
