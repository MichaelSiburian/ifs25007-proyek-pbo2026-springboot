package org.delcom.ifs25007springbootdelshare.domain.academic;

/** Satu mata kuliah pada kurikulum; practicum true bila di berkas diberi penanda "(+P)". */
public record Course(String name, boolean practicum) {}
