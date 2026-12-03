package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Color;

public interface ColorService {

    /**
     * @throws org.springframework.dao.DataIntegrityViolationException if a colour with this name already exists
     */
    Color createColor(String name, String hex);
}
