package com.jdb.mbapi.transtermbapi.model.lapnet;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;

@Data
@JsonPropertyOrder({ "THB" })
public class FeelistThb {

	@JsonProperty("THB")
	private List<Thb> THB = null;
}
