package com.snellefiets.daytoolstation.client.parts;

/** Takes the material out of the name of a tool part. */
final class PartName {

    /** Tinkers puts the material here, in every language. */
    private static final String MATERIAL = "%%material";

    private PartName() {}

    static String withoutMaterial(String nameWithPlaceholder) {
        return nameWithPlaceholder.replace(MATERIAL, "")
            .replaceAll(" {2,}", " ")
            .trim();
    }
}
