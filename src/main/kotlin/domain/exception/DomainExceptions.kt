package com.prac.domain.exception

open class DomainException(message: String) : RuntimeException(message)

class ValidationException(message: String) : DomainException(message)

class UnauthorizedException(message: String) : DomainException(message)

class NotFoundException(message: String) : DomainException(message)
