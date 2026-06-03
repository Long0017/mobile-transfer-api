package com.jdb.mbapi.transtermbapi.model.lapnet;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;

@Data
@JsonPropertyOrder({ "CNY" })
public class FeelistCny {

	@JsonProperty("CNY")
	private List<Cny> CNY = null;
}
