# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**
The main challenge is that many costs are shared. Rent, utilities, management and some staff serve several stores or products at once, so we need a clear and agreed rule for how to split them (for example by volume handled, by floor space used, or by number of orders). Whatever rule we pick, people need to understand and trust it, otherwise the numbers won't be used.

Other challenges:
- Data comes from different places (payroll, WMS, transport invoices, finance), often in different formats and at different times.
- Costs need a consistent key to attach to. In this system the Business Unit Code is a good candidate for warehouses, but stores and transport routes need one as well.
- Timing: invoices arrive late, and some costs (like a yearly contract) have to be spread over months.

Questions I would ask first:
- Who will use these numbers, and for which decisions? (Pricing, budget reviews, closing a warehouse?)
- How are costs allocated today, even if it's done manually in spreadsheets?
- How detailed do we need to be: per warehouse, per store, per product, per order?
- How often is the data needed: monthly is often enough, real time rarely is.
- Which source systems hold the cost data, and who owns them?

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
Before choosing strategies, I would first make sure we can measure costs reliably (Scenario 1). Without a baseline, we can't tell whether a change actually saved money or just moved the cost somewhere else.

Possible strategies:
- Better use of warehouse capacity: avoid warehouses that are mostly empty, or move stock so fewer locations serve the same stores.
- Smarter transport: combine shipments, plan routes better, and serve stores from the nearest suitable warehouse.
- Labour planning based on expected volume, to reduce overtime and idle time.
- Inventory levels: holding too much stock costs space and money, holding too little causes urgent, expensive deliveries.

To prioritise, I would compare the expected saving with the effort and the risk to service. I would start with a few changes that are cheap to try, measure the result, and only then roll them out more widely. Service level (for example on-time delivery to stores) should be tracked next to cost, so we notice if a saving hurts quality.

Questions I would ask:
- What are the biggest cost categories today?
- What service levels must not get worse?
- Are there constraints, such as long-term contracts or locations that can't change?

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
Finance is usually the source of truth for actual costs, so the Cost Control Tool is only useful if its numbers match what finance reports. Integration avoids double data entry, reduces manual errors, and lets people compare planned and actual costs without exporting spreadsheets.

Things I would pay attention to:
- Agree on shared identifiers first (cost centres, Business Unit Codes, store IDs) and keep a mapping table where the systems use different codes.
- Decide what really needs to be real time. In practice, near real time or daily syncs are often enough, and they are simpler and more reliable.
- Make the integration reliable: retries, idempotent processing so the same record isn't counted twice, and alerts when a sync fails.
- Run regular reconciliation checks, for example comparing monthly totals between both systems, so mismatches are found early.
- Keep an audit trail of what was received and when.

This is similar to what we did for the Store task in this assignment: data is only sent to the legacy system after it is committed in our database, so the other system never receives unconfirmed data. For a financial integration, I would go further and use something like an outbox pattern so no update is lost if the other system is down.

Questions I would ask:
- Which financial system is used, and what integration options does it offer (API, files, events)?
- Who owns the data when the two systems disagree?
- Are there compliance or audit requirements?

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
Budgeting and forecasting help the company plan staff, space and transport ahead of time instead of reacting to problems. In fulfilment, volumes change a lot with seasons and promotions, so a forecast based on these patterns is much more useful than a flat yearly number.

What I would take into account when designing it:
- Use historical cost and volume data as the starting point, which again depends on good cost tracking.
- Separate fixed costs (rent, contracts) from variable costs (labour per order, transport per shipment), because they behave differently when volume changes.
- Include known events: peak season, promotions, new stores, warehouse openings or replacements.
- Compare budget vs. actual regularly and show the difference clearly, so people can act on it.
- Start simple (for example last year's numbers adjusted for expected growth) and only add more advanced forecasting if the simple version isn't accurate enough.
- Allow scenarios like "what if volume grows 10%", since forecasts are never exact.

Questions I would ask:
- Who creates the budget today, and how often is it reviewed?
- How accurate do forecasts need to be to be useful?
- How much reliable historical data is available?

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
Preserving cost history is important because the replacement itself is a business decision that needs to be checked later: did the new warehouse actually lower costs or improve service compared to the old one? Without the old warehouse's history, there is nothing to compare against.

The way replacement works in this system helps with that: the old warehouse is archived instead of deleted, and the new one reuses the same Business Unit Code. Costs can then be followed for the business unit over time, while still being able to tell which costs belong to the old and which to the new warehouse (using the creation and archive dates).

Cost control points I would consider:
- One-time replacement costs (moving stock, setup, running both warehouses for a short time) should be tracked separately from normal running costs, otherwise the first months of the new warehouse look worse than they are.
- The new warehouse should get its own budget, based on the old warehouse's history but adjusted for the differences (capacity, location, contracts).
- Historical reports must keep working after a replacement, so they should not depend only on the currently active warehouse.

Questions I would ask:
- Why is the warehouse being replaced: cost, capacity, location, or contract end?
- What would make the replacement a success, and how will we measure it?
- How long do cost records need to be kept for finance and audit purposes?

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
