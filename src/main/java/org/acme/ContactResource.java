package org.acme;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.acme.mapper.ContactMapper;

import java.util.Optional;

@Path("/api/contact")
@Produces("application/json")
@Consumes
public class ContactResource {

  @Inject private EntityManager entityManager;
  @Inject private ContactMapper mapper;

  @GET
  public Response getAllContacts() {
    return Optional.of(entityManager.createQuery("FROM Contact", Contact.class).getResultList())
        .map(resp -> Response.ok(resp).build())
        .orElse(Response.noContent().build());
  }

  @GET
  @Path("/{id}")
  public Response getContactById(@PathParam("id") Long id) {
    return Optional.ofNullable(entityManager.find(Contact.class, id))
        .map(resp -> Response.ok(resp).build())
        .orElse(Response.status(Response.Status.NOT_FOUND).build());
  }

  @POST
  @Transactional
  public Response createContact(Contact contact) {
    entityManager.persist(contact);
    return Response.status(Response.Status.CREATED).build();
  }

  @PUT
  @Path("/{id}")
  @Transactional
  public Response updateContact(@PathParam("id") Long id, Contact contact) {
    return Optional.of(entityManager.find(Contact.class, id))
        .map(mapper::toUpdateContact)
        .map(
            resp -> {
              entityManager.merge(resp);
              return Response.ok(resp).build();
            })
        .orElse(Response.status(Response.Status.NOT_FOUND).build());
  }

  @DELETE
  @Path("/{id}")
  @Transactional
  public Response deleteContact(@PathParam("id") Long id) {
    return Optional.of(entityManager.find(Contact.class, id))
        .map(
            resp -> {
              entityManager.remove(resp);
              return Response.noContent().build();
            })
        .orElse(Response.status(Response.Status.NOT_FOUND).build());
  }

  @PUT
  @Path("/{email}")
  @Transactional
  public Response updateContactByEmail(@PathParam("email") String email, Contact contact) {
    return Optional.of(
            entityManager
                .createQuery("SELECT * FROM Contact WHERE email = :email", Contact.class)
                .setParameter("email", email)
                .getSingleResultOrNull())
        .map(mapper::toUpdateContact)
        .map(
            resp -> {
              entityManager.merge(resp);
              return Response.ok(resp).build();
            })
        .orElse(Response.status(Response.Status.NOT_FOUND).build());
  }

  @GET
  @Path("/{email}")
  public Response getContactByEmail(@PathParam("email") String email) {
    return Optional.of(
            entityManager
                .createQuery("SELECT * FROM Contact WHERE email = :email", Contact.class)
                .setParameter("email", email)
                .getSingleResultOrNull())
        .map(resp -> Response.ok(resp).build())
        .orElse(Response.status(Response.Status.NOT_FOUND).build());
  }

  @GET
  @Path("/search")
  public Response searchContact(@QueryParam("email") String email) {
    return Optional.of(
            entityManager
                .createQuery("SELECT * FROM Contact WHERE email = :email", Contact.class)
                .setParameter("email", "%" + email + "%")
                .getSingleResultOrNull())
        .map(resp -> Response.ok(resp).build())
        .orElse(Response.noContent().build());
  }
}
