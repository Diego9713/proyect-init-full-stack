package org.acme.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.Contact;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.CDI)
@ApplicationScoped
public interface ContactMapper {

  @Mapping(target = "name", source = "name")
  @Mapping(target = "email", source = "email")
  Contact toUpdateContact(Contact contact);
}
