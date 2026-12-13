package org.delcom.ifs25007springbootdelshare.domain.entity;

/** Identitas yang sudah diverifikasi Google (email terverifikasi) untuk masuk atau daftar cepat. */
public record GoogleProfile(String subject, String email, String name, String pictureUrl) {}
