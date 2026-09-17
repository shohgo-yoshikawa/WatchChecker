package com.yoshikawa.watchchecker.domain;

import lombok.Data;

@Data
public class Admin {
	private Integer id;
	private String loginId;
	private String loginPass;
}
