package com.yoshikawa.watchchecker.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class Watch {
	private Integer id;

	@NotNull(message = "ブランドを選択してください")
	private Integer brandId;

	private String brandName;
	
	@NotBlank(message = "モデル名を書いてください")
	@Size(max = 100, message = "モデル名は100文字以内で入力してください")
	private String modelName;

	@NotBlank(message = "駆動方式を選択してください")
	private String driveType;

	@NotBlank(message = "型番を入力してください")
	@Size(max = 20, message = "型番は２０字以内で入力してください")
	private String modelNumber;

	private LocalDate lastUsedAt;
	private LocalDate lastMaintenanceAt;
	private LocalDate batteryUpdatedAt;

	@Size(max = 500, message = "メモは500文字以内で入力してください")
	private String memo;
	private LocalDateTime createdAt;
	
	//最後に稼働してから何日経過したかを返す
	public long getDaysSinceLastUsed() {
		//稼働記録がない場合
		if(lastUsedAt == null) {
			return -1;
		}
		//最後に稼働した日から今日までの日数
		return ChronoUnit.DAYS.between(
				lastUsedAt,
				LocalDate.now()
				);
		
	}
}
