package uk.gov.beis.els.api.categories.tumbledryers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.beis.els.api.common.RescaledInternetLabelApiForm;
import uk.gov.beis.els.categories.internetlabelling.model.InternetLabelOrientation;
import uk.gov.beis.els.categories.internetlabelling.service.InternetLabelService;
import uk.gov.beis.els.categories.tumbledryers.model.rescaled.RescaledTumbleDryersForm;
import uk.gov.beis.els.categories.tumbledryers.service.RescaledTumbleDryersService;
import uk.gov.beis.els.model.ProductMetadata;
import uk.gov.beis.els.service.DocumentRendererService;

@RestController
@RequestMapping("${api.v1.base_path}/tumble-dryers")
@Tag(name = "Tumble dryers", description = "Generate labels for tumble dryers")
public class TumbleDryerApiController {

  private final InternetLabelService internetLabelService;
  private final DocumentRendererService documentRendererService;
  private final RescaledTumbleDryersService rescaledTumbleDryersService;

  @Autowired
  public TumbleDryerApiController(
      InternetLabelService internetLabelService,
      DocumentRendererService documentRendererService, RescaledTumbleDryersService rescaledTumbleDryersService) {
    this.internetLabelService = internetLabelService;
    this.documentRendererService = documentRendererService;
    this.rescaledTumbleDryersService = rescaledTumbleDryersService;
  }

  @Operation(
      summary = "Rescaled tumble dryers: energy label",
      description = "You must attach the label to the front or top of the product so that it’s easy to see. It must be at least 96mm x 192mm when printed."
  )
  @PostMapping("/rescaled/energy-label")
  public Object rescaledTumbleDryer(@RequestBody @Valid RescaledTumbleDryersForm form) {
    return documentRendererService.processApiResponse(rescaledTumbleDryersService.generateHtml(form));
  }

  @Operation(summary = "Rescaled tumble dryers: arrow image")
  @PostMapping("/rescaled/arrow-image")
  public Object rescaledTumbleDryerInternetLabel(@Valid @RequestBody RescaledTumbleDryerInternetLabelApiForm form) {
    
    // Convert to generic form and hardcode label orientation to left facing.
    // Required as rescaled tumble dryers to not allow label orientations to be specified.
    var rescaledInternetLabelApiForm = new RescaledInternetLabelApiForm();
    rescaledInternetLabelApiForm.setLabelColour(form.getLabelColour());
    rescaledInternetLabelApiForm.setProductPriceHeightPx(form.getProductPriceHeightPx());
    rescaledInternetLabelApiForm.setLabelFormat(form.getLabelFormat());
    rescaledInternetLabelApiForm.setLabelOrientation(InternetLabelOrientation.LEFT.name());
    
    return documentRendererService.processInternetLabelApiResponse(
        internetLabelService.generateInternetLabel(rescaledInternetLabelApiForm, form.getEfficiencyRating(), RescaledTumbleDryersService.LEGISLATION_CATEGORY_CURRENT, ProductMetadata.TUMBLE_DRYERS_RESCALED)
    );
  }
}
