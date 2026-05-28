package com.challenge.coupon.exception;

public enum ApplicationMessage {
	ID_REQUIRED("id e obrigatorio"),
	CODE_REQUIRED("codigo e obrigatorio"),
	DESCRIPTION_REQUIRED("descricao e obrigatoria"),
	INVALID_CODE_LENGTH("codigo deve ter exatamente 6 caracteres alfanumericos apos a sanitizacao"),
	DISCOUNT_VALUE_REQUIRED("valor do desconto e obrigatorio"),
	DISCOUNT_VALUE_BELOW_MINIMUM("valor do desconto deve ser maior ou igual a 0.5"),
	EXPIRATION_DATE_REQUIRED("data de expiracao e obrigatoria"),
	EXPIRATION_DATE_IN_THE_PAST("data de expiracao nao pode estar no passado"),
	COUPON_ALREADY_DELETED("cupom %s ja esta deletado"),
	COUPON_NOT_FOUND("cupom %s nao foi encontrado"),
	REQUEST_BODY_INVALID("corpo da requisicao e invalido");

	private final String template;

	ApplicationMessage(String template) {
		this.template = template;
	}

	public String text() {
		return template;
	}

	public String format(Object... args) {
		return template.formatted(args);
	}
}
