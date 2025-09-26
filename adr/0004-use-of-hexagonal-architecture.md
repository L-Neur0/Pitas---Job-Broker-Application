# 4. Use of Hexagonal Architecture

Date: 2024-09-30

## Status

Accepted

## Context
The PITAS application is responsible for managing job assignments, internal and external worker scheduling, as well as facilitating the bidding process for external workers via an auction house and credit system.

The goal is to decide how to structure a single service in the PITAS application.

## Decision

We will use hexagonal architecture to implement our services in the PITAS application. 

We made this decision because this architectural style was taught in the lecture and the code provided, we need to extend already is based upon this architectural style.

## Consequences

We could use the code provided by the lecturer and could extend it with our own code. This will make it easier for us to understand the code and to extend it with our own code. Also we learn the concept taught in the lecture and can apply it to a real-world project.

It could be challenging for us, due it is a completely new concept for us and we need to learn how to use it. This could take some time and could slow down the development process.