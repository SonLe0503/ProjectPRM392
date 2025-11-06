using System;
using System.Collections.Generic;

namespace ProjectPRM392.Models;

public partial class PaymentTransaction
{
    public int TransactionId { get; set; }

    public int? OrderId { get; set; }

    public decimal Amount { get; set; }

    public DateTime? PaymentDate { get; set; }

    public string? PaymentStatus { get; set; }

    public virtual Order? Order { get; set; }
}
