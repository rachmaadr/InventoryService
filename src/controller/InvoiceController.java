package controller;

import dto.InvoiceRequestDto;
import dto.InvoiceResponseDto;
import service.InvoiceService;

import javax.validation.Valid;

/**
 * InvoiceController exposes endpoints for invoice calculation.
 */
@Controller("/invoice")
public class InvoiceController {

  @Inject
  private InvoiceService invoiceService;

  @Post(value = "/calculate", consumes = "application/json", produces = "application/json")
  public InvoiceResponseDto calculate(@Body @Valid InvoiceRequestDto req) {
    return invoiceService.calculate(req);
  }
}