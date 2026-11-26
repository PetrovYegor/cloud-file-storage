package com.github.petrovyegor.cloudfilestorage.model;

//ResourceType - Тип ресурса задан явным значением, а не булевым флагом или строкой. Компилятор не даст написать «FIIE» или перепутать значения
public enum ResourceType {
    FILE, DIRECTORY
}
