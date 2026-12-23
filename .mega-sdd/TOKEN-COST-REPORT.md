# Token cost report (cost-weighted)

- **Raw tokens:** 12.0M (11,985,383)
- **Cost-weighted:** 1.7M (1,749,837) cost-equivalent input tokens
- **Overstatement:** raw is **6.85x** the real cost (cache_read bills 0.1x; output 5x). Judge spend by the cost-weighted number.

| Token type | weight | raw | cost-weighted |
|---|---:|---:|---:|
| input_tokens | x1.00 | 456,293 | 456,293 |
| cache_creation_input_tokens | x1.25 | 0 | 0 |
| cache_read_input_tokens | x0.10 | 11,500,389 | 1,150,039 |
| output_tokens | x5.00 | 28,701 | 143,505 |

## By skill (cost-weighted, descending)

| Skill | turns | raw | cost-weighted | % of cost |
|---|---:|---:|---:|---:|
| mega-sdd:mega-sdd | 123 | 11,985,383 | 1,749,837 | 100.0% |

> Cost weights are Opus price ratios relative to 1 uncached input token (input x1, cache_creation x1.25, cache_read x0.1, output x5). The cost-weighted total is a price-faithful unit, not a raw count.
