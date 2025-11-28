// Calculates how much each member owes or is owed
// expenses = [
//   {
//     id: "e1",
//     title: "Taxi",
//     amount: 200,
//     paid_by: "u1",
//     split_type: "equal" | "custom",
//     shares: { u1: 100, u2: 100 }
//   }
// ]

export function calculateBalances(expenses) {
  const balances = {} // userId -> net balance

  expenses.forEach(exp => {
    const amount = Number(exp.amount)

    // Participants from shares or fallback to exp.participants (backend dependent)
    const participants = exp.shares
      ? Object.keys(exp.shares)
      : exp.participants || []

    if (!participants.length) return

    if (exp.split_type === "equal") {
      // equal split
      const shareAmount = amount / participants.length

      participants.forEach(userId => {
        balances[userId] = (balances[userId] || 0) - shareAmount
      })

      // payer gets full credit
      balances[exp.paid_by] = (balances[exp.paid_by] || 0) + amount

    } else {
      // custom split
      participants.forEach(userId => {
        const individualShare = Number(exp.shares[userId] || 0)
        balances[userId] = (balances[userId] || 0) - individualShare
      })

      balances[exp.paid_by] = (balances[exp.paid_by] || 0) + amount
    }
  })

  return balances
}
